package com.unitech.rdv_service.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Publie l'événement APRÈS le commit de la transaction : on ne publie jamais un rendez-vous
 * qui aurait été annulé par un rollback (ex. conflit 409).
 *
 * <p>Limite connue (à mentionner dans le dossier) : si RabbitMQ est indisponible juste après le commit,
 * l'événement est perdu. Le patron "transactional outbox" corrigerait ce point.
 */
@Component
public class RendezVousEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RendezVousEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RendezVousEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(OutgoingEvent event) {
        RendezVousEvent payload = event.payload();
        try {
            rabbitTemplate.convertAndSend(Messaging.EXCHANGE, event.routingKey(), payload, message -> {
                message.getMessageProperties().setMessageId(payload.eventId());
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                return message;
            });
            log.info("Événement {} publié (eventId={}, rendezVousId={}, routingKey={})",
                    payload.type(), payload.eventId(), payload.rendezVousId(), event.routingKey());
        } catch (AmqpException e) {
            log.error("Échec de publication de l'événement {} (eventId={}) : {}",
                    payload.type(), payload.eventId(), e.getMessage());
        }
    }
}
