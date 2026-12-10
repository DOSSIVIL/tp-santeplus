package com.unitech.composite_service.client;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CreneauInfo(Long id, LocalDate date, LocalTime heure, Long praticienId, PraticienInfo praticien) {
}
