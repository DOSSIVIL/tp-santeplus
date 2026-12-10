package com.unitech.composite_service.client;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RdvInfo(Long id, Long patientId, String patientNom, String patientPrenom, Long creneauId,
        Long praticienId, String praticienNom, LocalDate date, LocalTime heure, String statut,
        Instant dateCreation, Instant dateAnnulation) {
}
