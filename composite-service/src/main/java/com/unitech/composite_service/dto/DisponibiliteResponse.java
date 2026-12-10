package com.unitech.composite_service.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.unitech.composite_service.client.PraticienInfo;

public record DisponibiliteResponse(Long creneauId, LocalDate date, LocalTime heure, Long praticienId,
        PraticienInfo praticien, boolean disponible) {
}
