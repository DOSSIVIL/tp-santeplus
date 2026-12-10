package com.unitech.rdv_service.controller;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.rdv_service.dto.RendezVousResponse;
import com.unitech.rdv_service.dto.ReservationRequest;
import com.unitech.rdv_service.model.StatutRendezVous;
import com.unitech.rdv_service.service.RendezVousService;

import jakarta.validation.Valid;

/**
 * Les en-têtes X-User-Role / X-Patient-Id sont posés par la passerelle après vérification du JWT
 * (les services internes ne sont pas exposés directement aux clients).
 */
@RestController
@RequestMapping("/rendez-vous")
public class RendezVousController {

    private final RendezVousService service;

    public RendezVousController(RendezVousService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RendezVousResponse> reserver(@Valid @RequestBody ReservationRequest request,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Patient-Id", required = false) Long patientId) {
        RendezVousResponse cree = service.reserver(request, role, patientId);
        return ResponseEntity.created(URI.create("/rendez-vous/" + cree.id())).body(cree);
    }

    @PostMapping("/{id}/annulation")
    public RendezVousResponse annuler(@PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Patient-Id", required = false) Long patientId) {
        return service.annuler(id, role, patientId);
    }

    @GetMapping
    public List<RendezVousResponse> lister(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) StatutRendezVous statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Patient-Id", required = false) Long headerPatientId) {
        return service.lister(patientId, statut, du, au, role, headerPatientId);
    }

    @GetMapping("/praticien/{praticienId}")
    public List<RendezVousResponse> listerPourPraticien(@PathVariable Long praticienId,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Praticien-Id", required = false) Long headerPraticienId) {
        return service.listerPraticien(praticienId, role, headerPraticienId);
    }

    /** Créneaux actuellement occupés (utilisé par le service composite pour calculer les disponibilités). */
    @GetMapping("/creneaux-occupes")
    public List<Long> creneauxOccupes() {
        return service.creneauxOccupes();
    }

    @GetMapping("/{id}")
    public RendezVousResponse consulter(@PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Patient-Id", required = false) Long patientId) {
        return service.consulter(id, role, patientId);
    }
}
