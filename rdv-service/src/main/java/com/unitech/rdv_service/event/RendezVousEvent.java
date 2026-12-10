package com.unitech.rdv_service.event;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Contenu de l'événement publié sur RabbitMQ (JSON). {@code eventId} sert à l'idempotence
 * côté consommateur : un même événement reçu deux fois ne produit qu'un seul envoi.
 */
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
