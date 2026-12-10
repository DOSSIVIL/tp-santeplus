package com.unitech.praticien_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PraticienCreateRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotBlank String specialite,
        @NotBlank String site,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9._-]{3,40}$", message = "identifiant invalide") String username,
        @NotBlank @Size(min = 8, max = 72, message = "le mot de passe doit contenir entre 8 et 72 caractères") String password) {
}
