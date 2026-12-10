package com.unitech.praticien_service.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Créneau proposé par un praticien. Ce service ignore s'il est réservé :
 * l'état de réservation appartient au service Rendez-vous.
 */
@Entity
@Table(name = "creneaux",
        uniqueConstraints = @UniqueConstraint(name = "uk_creneau_praticien_date_heure",
                columnNames = { "praticien_id", "date_creneau", "heure_creneau" }))
public class Creneau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_creneau", nullable = false)
    private LocalDate dateCreneau;

    @Column(name = "heure_creneau", nullable = false)
    private LocalTime heureCreneau;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "praticien_id", nullable = false)
    private Praticien praticien;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDateCreneau() { return dateCreneau; }
    public void setDateCreneau(LocalDate dateCreneau) { this.dateCreneau = dateCreneau; }
    public LocalTime getHeureCreneau() { return heureCreneau; }
    public void setHeureCreneau(LocalTime heureCreneau) { this.heureCreneau = heureCreneau; }
    public Praticien getPraticien() { return praticien; }
    public void setPraticien(Praticien praticien) { this.praticien = praticien; }
}
