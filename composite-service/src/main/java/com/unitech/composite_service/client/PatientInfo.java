package com.unitech.composite_service.client;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PatientInfo(Long id, String nom, String prenom, LocalDate dateNaissance, String telephone,
        String email, String statut) {
}
