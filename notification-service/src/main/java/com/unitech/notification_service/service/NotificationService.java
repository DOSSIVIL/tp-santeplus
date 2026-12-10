package com.unitech.notification_service.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unitech.notification_service.config.FcmProperties;
import com.unitech.notification_service.event.Messaging;
import com.unitech.notification_service.event.RendezVousEvent;
import com.unitech.notification_service.model.Notification;
import com.unitech.notification_service.repository.NotificationRepository;
import com.unitech.notification_service.sender.CourrielSimuleSender;
import com.unitech.notification_service.sender.PushSender;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    static final String PUSH_TITRE = "SantéPlus";
    static final String PUSH_CORPS =
            "Votre rendez-vous a été mis à jour. Ouvrez votre espace patient pour le consulter.";

    private final NotificationRepository repository;
    private final CourrielSimuleSender courrielSender;
    private final PushSender pushSender;
    private final FcmProperties fcm;

    public NotificationService(NotificationRepository repository, CourrielSimuleSender courrielSender,
            PushSender pushSender, FcmProperties fcm) {
        this.repository = repository;
        this.courrielSender = courrielSender;
        this.pushSender = pushSender;
        this.fcm = fcm;
    }

    /**
     * Traite un événement une seule fois.
     *
     * @return false si l'événement avait déjà été traité (doublon ignoré)
     */
    @Transactional
    public boolean traiter(RendezVousEvent event) {
        if (event.eventId() == null || event.eventId().isBlank()) {
            log.error("Événement sans eventId ignoré : {}", event);
            return false;
        }
        if (repository.existsByEventId(event.eventId())) {
            log.info("Événement {} déjà traité : second envoi évité", event.eventId());
            return false;
        }

        boolean confirme = Messaging.TYPE_CONFIRME.equals(event.type());
        String verbe = confirme ? "est confirmé" : "a été annulé";

        Notification n = new Notification();
        n.setEventId(event.eventId());
        n.setType(event.type());
        n.setRendezVousId(event.rendezVousId());
        n.setPatientId(event.patientId());
        n.setDestinataire(event.patientEmail());
        n.setObjet(confirme ? "SantéPlus – Rendez-vous confirmé" : "SantéPlus – Rendez-vous annulé");
        n.setContenu("Bonjour " + event.patientPrenom() + " " + event.patientNom() + ",\n"
                + "Votre rendez-vous avec " + event.praticienNom() + " le " + event.date()
                + " à " + event.heure() + " " + verbe + ".\nL'équipe SantéPlus");
        n.setStatutCourriel("EN_COURS");
        n.setStatutPush("EN_COURS");
        n.setCreeLe(Instant.now());

        // Réserve l'eventId (contrainte UNIQUE) avant tout envoi.
        repository.saveAndFlush(n);

        courrielSender.envoyer(n.getDestinataire(), n.getObjet(), n.getContenu());
        n.setStatutCourriel("ENVOYE");

        try {
            String detail = pushSender.envoyer(fcm.getTestDeviceToken(), PUSH_TITRE, PUSH_CORPS,
                    Map.of("rendezVousId", String.valueOf(event.rendezVousId()), "type", event.type()));
            n.setStatutPush("ENVOYE");
            n.setDetailPush(tronquer(detail));
        } catch (Exception e) {
            // Le push est "au mieux" : son échec ne doit pas rejouer le courriel déjà envoyé.
            log.warn("Push FCM en échec pour l'événement {} : {}", event.eventId(), e.getMessage());
            n.setStatutPush("ECHEC");
            n.setDetailPush(tronquer(e.getMessage()));
        }
        repository.save(n);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Notification> lister(Long rendezVousId) {
        return rendezVousId == null
                ? repository.findAllByOrderByCreeLeDesc()
                : repository.findByRendezVousIdOrderByCreeLeDesc(rendezVousId);
    }

    private String tronquer(String s) {
        if (s == null) {
            return null;
        }
        return s.length() > 480 ? s.substring(0, 480) : s;
    }
}
