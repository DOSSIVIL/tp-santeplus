package com.unitech.patient_service.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.patient_service.dto.PatientRequest;
import com.unitech.patient_service.dto.PatientResponse;
import com.unitech.patient_service.dto.PatientCreateRequest;
import com.unitech.patient_service.dto.StatutRequest;
import com.unitech.patient_service.exception.ApiException;
import com.unitech.patient_service.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PatientResponse> creer(@Valid @RequestBody PatientCreateRequest request) {
        PatientResponse cree = service.creer(request);
        return ResponseEntity.created(URI.create("/patients/" + cree.id())).body(cree);
    }

    @GetMapping
    public List<PatientResponse> lister() {
        return service.lister();
    }

    /**
     * Les en-têtes X-User-Role / X-Patient-Id sont posés par la passerelle après vérification du JWT.
     * Un patient ne peut consulter que sa propre fiche.
     */
    @GetMapping("/{id}")
    public PatientResponse consulter(@PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Patient-Id", required = false) Long patientId) {
        if ("PATIENT".equals(role) && !id.equals(patientId)) {
            throw ApiException.forbidden("Vous ne pouvez consulter que votre propre fiche");
        }
        return service.consulter(id);
    }

    @PutMapping("/{id}")
    public PatientResponse mettreAJour(@PathVariable Long id, @Valid @RequestBody PatientRequest request) {
        return service.mettreAJour(id, request);
    }

    @PatchMapping("/{id}/statut")
    public PatientResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return service.changerStatut(id, request.statut());
    }
}
