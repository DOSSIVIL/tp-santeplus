package com.unitech.notification_service.dto;

import java.time.Instant;

import com.unitech.notification_service.model.Notification;

public record NotificationResponse(
        Long id,
        String eventId,
        String type,
        Long rendezVousId,
        Long patientId,
        String destinataire,
        String objet,
        String statutCourriel,
        String statutPush,
        String detailPush,
        Instant creeLe) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getEventId(), n.getType(), n.getRendezVousId(), n.getPatientId(),
                n.getDestinataire(), n.getObjet(), n.getStatutCourriel(), n.getStatutPush(), n.getDetailPush(),
                n.getCreeLe());
    }
}
