package com.unitech.notification_service.event;

/** Topologie RabbitMQ. Ce service est propriétaire de la file ; elle est durable. */
public final class Messaging {

    public static final String EXCHANGE = "rendezvous.events";
    public static final String QUEUE = "notifications.rendezvous.queue";
    public static final String BINDING_PATTERN = "rendezvous.*";

    public static final String DLX = "rendezvous.events.dlx";
    public static final String DLQ = "notifications.rendezvous.dlq";
    public static final String DLQ_ROUTING_KEY = "notifications.dead";

    public static final String TYPE_CONFIRME = "RendezVousConfirme";
    public static final String TYPE_ANNULE = "RendezVousAnnule";

    private Messaging() {
    }
}
