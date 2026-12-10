package com.unitech.rdv_service.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.unitech.rdv_service.client.CreneauInfo;
import com.unitech.rdv_service.client.PatientClient;
import com.unitech.rdv_service.client.PatientInfo;
import com.unitech.rdv_service.client.PraticienClient;
import com.unitech.rdv_service.dto.RendezVousResponse;
import com.unitech.rdv_service.dto.ReservationRequest;
import com.unitech.rdv_service.exception.ApiException;
import com.unitech.rdv_service.model.RendezVous;
import com.unitech.rdv_service.model.StatutRendezVous;
import com.unitech.rdv_service.repository.RendezVousRepository;
import com.unitech.rdv_service.repository.RendezVousSpecifications;

/** Orchestration d'une réservation : vérifications REST, puis écriture protégée par la base. */
@Service
public class RendezVousService {

    static final String ROLE_PATIENT = "PATIENT";
    static final String ROLE_PRATICIEN = "PRATICIEN";

    private final PatientClient patientClient;
    private final PraticienClient praticienClient;
    private final RendezVousWriter writer;
    private final RendezVousRepository repository;

    public RendezVousService(PatientClient patientClient, PraticienClient praticienClient,
            RendezVousWriter writer, RendezVousRepository repository) {
        this.patientClient = patientClient;
        this.praticienClient = praticienClient;
        this.writer = writer;
        this.repository = repository;
    }

    public RendezVousResponse reserver(ReservationRequest request, String role, Long headerPatientId) {
        if (ROLE_PATIENT.equals(role) && !request.patientId().equals(headerPatientId)) {
            throw ApiException.forbidden("Un patient ne peut réserver que pour lui-même");
        }

        PatientInfo patient = patientClient.trouver(request.patientId())
                .orElseThrow(() -> ApiException.notFound("Patient introuvable : " + request.patientId()));
        if (!patient.actif()) {
            throw ApiException.unprocessable("Le patient " + patient.id() + " est inactif : réservation refusée");
        }

        CreneauInfo creneau = praticienClient.trouverCreneau(request.creneauId())
                .orElseThrow(() -> ApiException.notFound("Créneau introuvable : " + request.creneauId()));

        // Réponse rapide dans le cas courant ; la contrainte d'unicité reste le vrai garde-fou.
        if (repository.existsByCreneauActifId(creneau.id())) {
            throw conflitCreneau(creneau.id());
        }
        try {
            return RendezVousResponse.from(writer.creerConfirme(patient, creneau));
        } catch (DataIntegrityViolationException | ConcurrencyFailureException e) {
            // Perdu la course : un autre patient (sur cette instance ou une autre) a été plus rapide.
            // (ConcurrencyFailureException : verrou/deadlock MySQL entre deux insertions simultanées du même créneau)
            throw conflitCreneau(creneau.id());
        }
    }

    public RendezVousResponse annuler(Long id, String role, Long headerPatientId) {
        RendezVous existant = repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Rendez-vous introuvable : " + id));
        verifierProprietaire(existant, role, headerPatientId);
        return RendezVousResponse.from(writer.annuler(id));
    }

    public RendezVousResponse consulter(Long id, String role, Long headerPatientId) {
        RendezVous r = repository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Rendez-vous introuvable : " + id));
        verifierProprietaire(r, role, headerPatientId);
        return RendezVousResponse.from(r);
    }

    public List<RendezVousResponse> lister(Long patientId, StatutRendezVous statut, LocalDate du, LocalDate au,
            String role, Long headerPatientId) {
        Long patientFiltre = patientId;
        if (ROLE_PATIENT.equals(role)) {
            if (patientId != null && !patientId.equals(headerPatientId)) {
                throw ApiException.forbidden("Vous ne pouvez consulter que vos propres rendez-vous");
            }
            patientFiltre = headerPatientId;
        }
        Sort tri = Sort.by(Sort.Direction.DESC, "dateRdv", "heureRdv");
        return repository.findAll(RendezVousSpecifications.filtre(patientFiltre, statut, du, au), tri).stream()
                .map(RendezVousResponse::from).toList();
    }

    public List<RendezVousResponse> listerPraticien(Long praticienId, String role, Long headerPraticienId) {
        if (!ROLE_PRATICIEN.equals(role) || praticienId == null || !praticienId.equals(headerPraticienId)) {
            throw ApiException.forbidden("Vous ne pouvez consulter que vos propres rendez-vous");
        }
        Sort tri = Sort.by(Sort.Direction.DESC, "dateRdv", "heureRdv");
        return repository.findAll(RendezVousSpecifications.filtre(null, praticienId, null, null, null), tri)
                .stream().map(RendezVousResponse::from).toList();
    }

    public List<Long> creneauxOccupes() {
        return repository.findCreneauxOccupes();
    }

    private void verifierProprietaire(RendezVous r, String role, Long headerPatientId) {
        if (ROLE_PATIENT.equals(role) && !r.getPatientId().equals(headerPatientId)) {
            throw ApiException.forbidden("Ce rendez-vous ne vous appartient pas");
        }
    }

    private ApiException conflitCreneau(Long creneauId) {
        return ApiException.conflict("Le créneau " + creneauId + " est déjà réservé");
    }
}
