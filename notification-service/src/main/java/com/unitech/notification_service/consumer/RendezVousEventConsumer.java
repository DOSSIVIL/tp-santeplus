package com.unitech.notification_service.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.unitech.notification_service.event.Messaging;
import com.unitech.notification_service.event.RendezVousEvent;
import com.unitech.notification_service.service.NotificationService;

/**
 * Consomme RendezVousConfirme / RendezVousAnnule. Tant que ce service est arrêté, les messages
 * restent dans la file durable ; ils sont livrés au redémarrage.
 */
@Component
public class RendezVousEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(RendezVousEventConsumer.class);

    private final NotificationService service;

    public RendezVousEventConsumer(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = Messaging.QUEUE)
    public void recevoir(RendezVousEvent event) {
        log.info("Événement reçu : type={} eventId={} rendezVousId={}",
                event.type(), event.eventId(), event.rendezVousId());
        try {
            service.traiter(event);
        } catch (DataIntegrityViolationException e) {
            // Même événement traité simultanément par une autre instance : doublon, on acquitte.
            log.info("Événement {} déjà pris en charge par une autre instance", event.eventId());
        }
    }
}
