package com.unitech.composite_service.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.composite_service.dto.DashboardResponse;
import com.unitech.composite_service.dto.DisponibiliteResponse;
import com.unitech.composite_service.dto.HistoriqueResponse;
import com.unitech.composite_service.service.DashboardService;

@RestController
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/dashboard/{patientId}")
    public DashboardResponse tableauDeBord(@PathVariable Long patientId) {
        return service.tableauDeBord(patientId);
    }

    @GetMapping("/dashboard/{patientId}/historique")
    public HistoriqueResponse historique(@PathVariable Long patientId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) String statut) {
        return service.historique(patientId, du, au, statut);
    }

    /** Créneaux des praticiens avec leur disponibilité (calculée à partir des rendez-vous confirmés). */
    @GetMapping("/disponibilites")
    public List<DisponibiliteResponse> disponibilites(@RequestParam(required = false) Long praticienId) {
        return service.disponibilites(praticienId);
    }
}
