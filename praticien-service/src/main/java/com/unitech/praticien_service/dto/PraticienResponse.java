package com.unitech.praticien_service.dto;

import com.unitech.praticien_service.model.Praticien;

public record PraticienResponse(Long id, String nom, String prenom, String specialite, String site, String username) {

    public static PraticienResponse from(Praticien p) {
        return new PraticienResponse(p.getId(), p.getNom(), p.getPrenom(), p.getSpecialite(), p.getSite(),
                p.getUsername());
    }
}
