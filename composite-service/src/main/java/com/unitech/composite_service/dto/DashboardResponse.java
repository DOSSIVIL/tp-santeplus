package com.unitech.composite_service.dto;

import java.time.Instant;
import java.util.List;

import com.unitech.composite_service.client.PatientInfo;
import com.unitech.composite_service.client.PraticienInfo;

/**
 * Tableau de bord patient : fiche administrative + prochains rendez-vous + praticiens concernés.
 * {@code avertissements} liste les données facultatives manquantes (dégradation gracieuse).
 */
public record DashboardResponse(
        PatientInfo patient,
        List<RendezVousDetail> prochainsRendezVous,
        List<PraticienInfo> praticiens,
        List<String> avertissements,
        Instant genereLe) {
}
