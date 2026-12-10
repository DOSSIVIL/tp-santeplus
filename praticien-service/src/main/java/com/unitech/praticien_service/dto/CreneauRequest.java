package com.unitech.praticien_service.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

public record CreneauRequest(
        @NotNull @FutureOrPresent LocalDate date,
        @NotNull LocalTime heure) {
}
