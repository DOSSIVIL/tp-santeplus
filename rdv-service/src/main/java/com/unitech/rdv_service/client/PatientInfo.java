package com.unitech.rdv_service.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PatientInfo(Long id, String nom, String prenom, String email, String statut) {

    public boolean actif() {
        return "ACTIF".equalsIgnoreCase(statut);
    }
}
