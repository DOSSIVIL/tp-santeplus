package com.unitech.composite_service.dto;

import java.time.LocalDate;
import java.util.List;

public record HistoriqueResponse(
        Long patientId,
        LocalDate du,
        LocalDate au,
        String statut,
        int total,
        List<RendezVousDetail> rendezVous,
        List<String> avertissements) {
}
