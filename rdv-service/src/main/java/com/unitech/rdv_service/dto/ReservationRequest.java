package com.unitech.rdv_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(
        @NotNull @Positive Long patientId,
        @NotNull @Positive Long creneauId) {
}
