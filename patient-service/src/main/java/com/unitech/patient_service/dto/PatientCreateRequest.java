package com.unitech.patient_service.dto;

import java.time.LocalDate;

import com.unitech.patient_service.model.StatutPatient;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PatientCreateRequest(
        @NotBlank String nom,
        @NotBlank String prenom,
        @NotNull @Past LocalDate dateNaissance,
        @NotBlank @Pattern(regexp = "^[0-9+ ().-]{6,20}$", message = "format de téléphone invalide") String telephone,
        @NotBlank @Email String email,
        StatutPatient statut,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9._-]{3,40}$", message = "identifiant invalide") String username,
        @NotBlank @Size(min = 8, max = 72, message = "le mot de passe doit contenir entre 8 et 72 caractères") String password) {
}
