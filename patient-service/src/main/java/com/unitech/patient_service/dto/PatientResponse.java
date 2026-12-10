package com.unitech.patient_service.dto;

import java.time.LocalDate;

import com.unitech.patient_service.model.Patient;
import com.unitech.patient_service.model.StatutPatient;

public record PatientResponse(
        Long id,
        String nom,
        String prenom,
        LocalDate dateNaissance,
        String telephone,
        String email,
        String username,
        StatutPatient statut) {

    public static PatientResponse from(Patient p) {
        return new PatientResponse(p.getId(), p.getNom(), p.getPrenom(), p.getDateNaissance(),
                p.getTelephone(), p.getEmail(), p.getUsername(), p.getStatut());
    }
}
