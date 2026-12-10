package com.unitech.notification_service.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Journal des notifications envoyées. La contrainte UNIQUE sur event_id est la garde d'idempotence :
 * un même événement RabbitMQ reçu deux fois ne peut produire qu'une seule ligne, donc un seul envoi.
 */
@Entity
@Table(name = "notifications",
        uniqueConstraints = @UniqueConstraint(name = "uk_notification_event_id", columnNames = "event_id"))
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(nullable = false, length = 40)
    private String type;

    @Column(name = "rendez_vous_id")
    private Long rendezVousId;

    @Column(name = "patient_id")
    private Long patientId;

    @Column(nullable = false, length = 120)
    private String destinataire;

    @Column(nullable = false, length = 200)
    private String objet;

    @Column(nullable = false, length = 1000)
    private String contenu;

    @Column(name = "statut_courriel", nullable = false, length = 20)
    private String statutCourriel;

    @Column(name = "statut_push", nullable = false, length = 20)
    private String statutPush;

    @Column(name = "detail_push", length = 500)
    private String detailPush;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getRendezVousId() { return rendezVousId; }
    public void setRendezVousId(Long rendezVousId) { this.rendezVousId = rendezVousId; }
    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }
    public String getDestinataire() { return destinataire; }
    public void setDestinataire(String destinataire) { this.destinataire = destinataire; }
    public String getObjet() { return objet; }
    public void setObjet(String objet) { this.objet = objet; }
    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
    public String getStatutCourriel() { return statutCourriel; }
    public void setStatutCourriel(String statutCourriel) { this.statutCourriel = statutCourriel; }
    public String getStatutPush() { return statutPush; }
    public void setStatutPush(String statutPush) { this.statutPush = statutPush; }
    public String getDetailPush() { return detailPush; }
    public void setDetailPush(String detailPush) { this.detailPush = detailPush; }
    public Instant getCreeLe() { return creeLe; }
    public void setCreeLe(Instant creeLe) { this.creeLe = creeLe; }
}
