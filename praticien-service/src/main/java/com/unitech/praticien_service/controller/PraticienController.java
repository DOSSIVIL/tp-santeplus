package com.unitech.praticien_service.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unitech.praticien_service.dto.CreneauRequest;
import com.unitech.praticien_service.dto.CreneauResponse;
import com.unitech.praticien_service.dto.PraticienCreateRequest;
import com.unitech.praticien_service.dto.PraticienRequest;
import com.unitech.praticien_service.dto.PraticienResponse;
import com.unitech.praticien_service.exception.ApiException;
import com.unitech.praticien_service.service.PraticienService;

import jakarta.validation.Valid;

@RestController
public class PraticienController {

    private final PraticienService service;

    public PraticienController(PraticienService service) {
        this.service = service;
    }

    @PostMapping("/praticiens")
    public ResponseEntity<PraticienResponse> creer(@Valid @RequestBody PraticienCreateRequest request) {
        PraticienResponse cree = service.creer(request);
        return ResponseEntity.created(URI.create("/praticiens/" + cree.id())).body(cree);
    }

    @GetMapping("/praticiens")
    public List<PraticienResponse> lister() {
        return service.lister();
    }

    @GetMapping("/praticiens/{id}")
    public PraticienResponse consulter(@PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Praticien-Id", required = false) Long praticienId) {
        verifierProprietaire(id, role, praticienId);
        return service.consulter(id);
    }

    @PutMapping("/praticiens/{id}")
    public PraticienResponse mettreAJour(@PathVariable Long id, @Valid @RequestBody PraticienRequest request) {
        return service.mettreAJour(id, request);
    }

    @PostMapping("/praticiens/{id}/creneaux")
    public ResponseEntity<CreneauResponse> ajouterCreneau(@PathVariable Long id,
            @Valid @RequestBody CreneauRequest request,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Praticien-Id", required = false) Long praticienId) {
        verifierProprietaire(id, role, praticienId);
        CreneauResponse cree = service.ajouterCreneau(id, request);
        return ResponseEntity.created(URI.create("/creneaux/" + cree.id())).body(cree);
    }

    @GetMapping("/praticiens/{id}/creneaux")
    public List<CreneauResponse> creneauxDuPraticien(@PathVariable Long id,
            @RequestHeader(value = "X-User-Role", required = false) String role,
            @RequestHeader(value = "X-Praticien-Id", required = false) Long praticienId) {
        verifierProprietaire(id, role, praticienId);
        return service.creneauxDuPraticien(id);
    }

    @GetMapping("/creneaux")
    public List<CreneauResponse> creneaux(@RequestParam(required = false) Long praticienId) {
        return service.tousLesCreneaux(praticienId);
    }

    @GetMapping("/creneaux/{id}")
    public CreneauResponse consulterCreneau(@PathVariable Long id) {
        return service.consulterCreneau(id);
    }

    private void verifierProprietaire(Long id, String role, Long praticienId) {
        if ("PRATICIEN".equals(role) && !id.equals(praticienId)) {
            throw ApiException.forbidden("Vous ne pouvez consulter ou gérer que vos propres créneaux");
        }
    }
}
