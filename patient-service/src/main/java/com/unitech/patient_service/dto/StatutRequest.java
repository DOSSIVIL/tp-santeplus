package com.unitech.patient_service.dto;

import com.unitech.patient_service.model.StatutPatient;

import jakarta.validation.constraints.NotNull;

public record StatutRequest(@NotNull StatutPatient statut) {
}
