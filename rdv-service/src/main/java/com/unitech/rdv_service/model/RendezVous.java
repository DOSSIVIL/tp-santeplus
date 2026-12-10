package com.unitech.rdv_service.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Rendez-vous. Ce service est seul responsable de l'état de réservation d'un créneau.
 *
 * <p>Garantie "un seul rendez-vous confirmé par créneau" : la colonne {@code creneau_actif_id}
 * contient l'id du créneau tant que le rendez-vous est CONFIRME, et NULL après annulation.
 * Une contrainte UNIQUE sur cette colonne est contrôlée par la base de données elle-même, donc
 * partagée par toutes les instances du service (les NULL multiples sont autorisés : l'historique
 * des annulations n'est pas limité).
 */
@Entity
@Table(name = "rendez_vous",
        uniqueConstraints = @UniqueConstraint(name = "uk_rdv_creneau_actif", columnNames = "creneau_actif_id"))
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "creneau_id", nullable = false)
    private Long creneauId;

    /** Copie figée (snapshot) au moment de la réservation : le service Rendez-vous reste autonome. */
    @Column(name = "praticien_id", nullable = false)
    private Long praticienId;

    @Column(name = "praticien_nom", nullable = false, length = 160)
    private String praticienNom;

    @Column(name = "date_rdv", nullable = false)
    private LocalDate dateRdv;

    @Column(name = "heure_rdv", nullable = false)
    private LocalTime heureRdv;

    @Column(name = "patient_nom", nullable = false, length = 80)
    private String patientNom;

    @Column(name = "patient_prenom", nullable = false, length = 80)
    private String patientPrenom;

    @Column(name = "patient_email", nullable = false, length = 120)
    private String patientEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutRendezVous statut;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    @Column(name = "date_annulation")
    private Instant dateAnnulation;

    @Column(name = "creneau_actif_id")
    private Long creneauActifId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public Long getCreneauId() { return creneauId; }
    public void setCreneauId(Long creneauId) { this.creneauId = creneauId; }
    public Long getPraticienId() { return praticienId; }
    public void setPraticienId(Long praticienId) { this.praticienId = praticienId; }
    public String getPraticienNom() { return praticienNom; }
    public void setPraticienNom(String praticienNom) { this.praticienNom = praticienNom; }
    public LocalDate getDateRdv() { return dateRdv; }
    public void setDateRdv(LocalDate dateRdv) { this.dateRdv = dateRdv; }
    public LocalTime getHeureRdv() { return heureRdv; }
    public void setHeureRdv(LocalTime heureRdv) { this.heureRdv = heureRdv; }
    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String patientNom) { this.patientNom = patientNom; }
    public String getPatientPrenom() { return patientPrenom; }
    public void setPatientPrenom(String patientPrenom) { this.patientPrenom = patientPrenom; }
    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }
    public StatutRendezVous getStatut() { return statut; }
    public void setStatut(StatutRendezVous statut) { this.statut = statut; }
    public Instant getDateCreation() { return dateCreation; }
    public void setDateCreation(Instant dateCreation) { this.dateCreation = dateCreation; }
    public Instant getDateAnnulation() { return dateAnnulation; }
    public void setDateAnnulation(Instant dateAnnulation) { this.dateAnnulation = dateAnnulation; }
    public Long getCreneauActifId() { return creneauActifId; }
    public void setCreneauActifId(Long creneauActifId) { this.creneauActifId = creneauActifId; }
}
