package com.unitech.notification_service.event;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Contrat d'événement publié par le service Rendez-vous (copie locale : aucun code partagé entre services). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record RendezVousEvent(
        String eventId,
        String type,
        Instant occurredAt,
        Long rendezVousId,
        Long patientId,
        String patientNom,
        String patientPrenom,
        String patientEmail,
        Long creneauId,
        Long praticienId,
        String praticienNom,
        LocalDate date,
        LocalTime heure) {
}
