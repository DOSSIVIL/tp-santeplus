package com.unitech.patient_service.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unitech.patient_service.dto.PatientRequest;
import com.unitech.patient_service.dto.PatientResponse;
import com.unitech.patient_service.dto.PatientCreateRequest;
import com.unitech.patient_service.exception.ApiException;
import com.unitech.patient_service.model.Patient;
import com.unitech.patient_service.model.StatutPatient;
import com.unitech.patient_service.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository repository;
    private final PasswordEncoder passwordEncoder;

    public PatientService(PatientRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PatientResponse creer(PatientCreateRequest request) {
        String username = normaliserUsername(request.username());
        if (repository.existsByUsernameIgnoreCase(username)) {
            throw ApiException.conflict("Cet identifiant est déjà utilisé");
        }
        Patient patient = new Patient();
        appliquer(patient, new PatientRequest(request.nom(), request.prenom(), request.dateNaissance(),
                request.telephone(), request.email(), request.statut()));
        patient.setUsername(username);
        patient.setPasswordHash(passwordEncoder.encode(request.password()));
        if (request.statut() == null) {
            patient.setStatut(StatutPatient.ACTIF);
        }
        try {
            return PatientResponse.from(repository.saveAndFlush(patient));
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("Cet identifiant est déjà utilisé");
        }
    }

    @Transactional
    public PatientResponse mettreAJour(Long id, PatientRequest request) {
        Patient patient = trouver(id);
        appliquer(patient, request);
        return PatientResponse.from(repository.save(patient));
    }

    @Transactional
    public PatientResponse changerStatut(Long id, StatutPatient statut) {
        Patient patient = trouver(id);
        patient.setStatut(statut);
        return PatientResponse.from(repository.save(patient));
    }

    @Transactional(readOnly = true)
    public PatientResponse consulter(Long id) {
        return PatientResponse.from(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> lister() {
        return repository.findAllByOrderByNomAscPrenomAsc().stream().map(PatientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AuthenticatedAccount authentifier(String username, String password) {
        if (username == null || password == null) {
            return AuthenticatedAccount.refuse();
        }
        Optional<Patient> patient = repository.findByUsernameIgnoreCase(normaliserUsername(username));
        if (patient.isEmpty() || patient.get().getPasswordHash() == null
                || !passwordEncoder.matches(password, patient.get().getPasswordHash())) {
            return AuthenticatedAccount.refuse();
        }
        Patient compte = patient.get();
        return new AuthenticatedAccount(true, compte.getId(), compte.getUsername(), compte.getNom(), compte.getPrenom());
    }

    private Patient trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Patient introuvable : " + id));
    }

    private void appliquer(Patient patient, PatientRequest r) {
        patient.setNom(r.nom());
        patient.setPrenom(r.prenom());
        patient.setDateNaissance(r.dateNaissance());
        patient.setTelephone(r.telephone());
        patient.setEmail(r.email());
        if (r.statut() != null) {
            patient.setStatut(r.statut());
        }
    }

    private String normaliserUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public record AuthenticatedAccount(boolean authenticated, Long id, String username, String nom, String prenom) {
        static AuthenticatedAccount refuse() {
            return new AuthenticatedAccount(false, null, null, null, null);
        }
    }
}
