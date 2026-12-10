package com.unitech.rdv_service.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.unitech.rdv_service.client.CreneauInfo;
import com.unitech.rdv_service.client.PatientInfo;
import com.unitech.rdv_service.event.Messaging;
import com.unitech.rdv_service.event.OutgoingEvent;
import com.unitech.rdv_service.event.RendezVousEvent;
import com.unitech.rdv_service.exception.ApiException;
import com.unitech.rdv_service.model.RendezVous;
import com.unitech.rdv_service.model.StatutRendezVous;
import com.unitech.rdv_service.repository.RendezVousRepository;

/**
 * Écritures transactionnelles. Séparé de {@link RendezVousService} pour que la violation de contrainte
 * (levée au flush) sorte de la transaction, déjà annulée, avant d'être traduite en HTTP 409.
 */
@Component
public class RendezVousWriter {

    private final RendezVousRepository repository;
    private final ApplicationEventPublisher events;

    public RendezVousWriter(RendezVousRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    /**
     * INSERT avec creneau_actif_id = creneau_id. Si un autre rendez-vous confirmé existe déjà pour ce créneau
     * (même créé par une autre instance), la base lève une violation d'unicité (DataIntegrityViolationException).
     */
    @Transactional
    public RendezVous creerConfirme(PatientInfo patient, CreneauInfo creneau) {
        RendezVous r = new RendezVous();
        r.setPatientId(patient.id());
        r.setPatientNom(patient.nom());
        r.setPatientPrenom(patient.prenom());
        r.setPatientEmail(patient.email());
        r.setCreneauId(creneau.id());
        r.setPraticienId(creneau.praticienId());
        r.setPraticienNom("Dr " + creneau.praticien().prenom() + " " + creneau.praticien().nom());
        r.setDateRdv(creneau.date());
        r.setHeureRdv(creneau.heure());
        r.setStatut(StatutRendezVous.CONFIRME);
        r.setDateCreation(Instant.now());
        r.setCreneauActifId(creneau.id());

        RendezVous saved = repository.saveAndFlush(r);
        events.publishEvent(new OutgoingEvent(Messaging.ROUTING_CONFIRME,
                construireEvenement(saved, Messaging.TYPE_CONFIRME)));
        return saved;
    }

    /** Annulation : le statut passe à ANNULE et creneau_actif_id à NULL, ce qui libère le créneau. */
    @Transactional
    public RendezVous annuler(Long id) {
        RendezVous r = repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Rendez-vous introuvable : " + id));
        if (r.getStatut() == StatutRendezVous.ANNULE) {
            throw ApiException.conflict("Ce rendez-vous est déjà annulé");
        }
        r.setStatut(StatutRendezVous.ANNULE);
        r.setDateAnnulation(Instant.now());
        r.setCreneauActifId(null);

        RendezVous saved = repository.saveAndFlush(r);
        events.publishEvent(new OutgoingEvent(Messaging.ROUTING_ANNULE,
                construireEvenement(saved, Messaging.TYPE_ANNULE)));
        return saved;
    }

    private RendezVousEvent construireEvenement(RendezVous r, String type) {
        return new RendezVousEvent(UUID.randomUUID().toString(), type, Instant.now(), r.getId(),
                r.getPatientId(), r.getPatientNom(), r.getPatientPrenom(), r.getPatientEmail(),
                r.getCreneauId(), r.getPraticienId(), r.getPraticienNom(), r.getDateRdv(), r.getHeureRdv());
    }
}
