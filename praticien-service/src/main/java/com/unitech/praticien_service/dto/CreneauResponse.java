package com.unitech.praticien_service.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.unitech.praticien_service.model.Creneau;

public record CreneauResponse(Long id, LocalDate date, LocalTime heure, Long praticienId, PraticienResponse praticien) {

    public static CreneauResponse from(Creneau c) {
        return new CreneauResponse(c.getId(), c.getDateCreneau(), c.getHeureCreneau(),
                c.getPraticien().getId(), PraticienResponse.from(c.getPraticien()));
    }
}
