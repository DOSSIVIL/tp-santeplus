package com.unitech.rdv_service.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.unitech.rdv_service.model.RendezVous;
import com.unitech.rdv_service.model.StatutRendezVous;

public record RendezVousResponse(
        Long id,
        Long patientId,
        String patientNom,
        String patientPrenom,
        Long creneauId,
        Long praticienId,
        String praticienNom,
        LocalDate date,
        LocalTime heure,
        StatutRendezVous statut,
        Instant dateCreation,
        Instant dateAnnulation) {

    public static RendezVousResponse from(RendezVous r) {
        return new RendezVousResponse(r.getId(), r.getPatientId(), r.getPatientNom(), r.getPatientPrenom(),
                r.getCreneauId(), r.getPraticienId(), r.getPraticienNom(), r.getDateRdv(), r.getHeureRdv(),
                r.getStatut(), r.getDateCreation(), r.getDateAnnulation());
    }
}
