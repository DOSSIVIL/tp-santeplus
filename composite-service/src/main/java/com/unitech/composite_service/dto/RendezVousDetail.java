package com.unitech.composite_service.dto;

import com.unitech.composite_service.client.PraticienInfo;
import com.unitech.composite_service.client.RdvInfo;

/** Rendez-vous enrichi des informations du praticien (null si le service Praticiens est injoignable). */
public record RendezVousDetail(RdvInfo rendezVous, PraticienInfo praticien) {
}
