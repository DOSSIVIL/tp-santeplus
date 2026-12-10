package com.unitech.praticien_service.dto;

import jakarta.validation.constraints.NotBlank;

public record PraticienRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank String specialite,
        @NotBlank String site) {
}
