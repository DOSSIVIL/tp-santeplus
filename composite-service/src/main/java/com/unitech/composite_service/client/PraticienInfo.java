package com.unitech.composite_service.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PraticienInfo(Long id, String nom, String prenom, String specialite, String site) {
}
