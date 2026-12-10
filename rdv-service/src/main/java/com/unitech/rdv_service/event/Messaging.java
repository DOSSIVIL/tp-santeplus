package com.unitech.rdv_service.event;

/**
 * Noms RabbitMQ du contrat d'événements. La même topologie est déclarée par le service
 * Notifications (propriétaire de la file) : ainsi la file existe même si Notifications est arrêté.
 */
public final class Messaging {

    public static final String EXCHANGE = "rendezvous.events";
    public static final String QUEUE = "notifications.rendezvous.queue";
    public static final String BINDING_PATTERN = "rendezvous.*";

    public static final String ROUTING_CONFIRME = "rendezvous.confirme";
    public static final String ROUTING_ANNULE = "rendezvous.annule";

    public static final String DLX = "rendezvous.events.dlx";
    public static final String DLQ = "notifications.rendezvous.dlq";
    public static final String DLQ_ROUTING_KEY = "notifications.dead";

    public static final String TYPE_CONFIRME = "RendezVousConfirme";
    public static final String TYPE_ANNULE = "RendezVousAnnule";

    private Messaging() {
    }
}
