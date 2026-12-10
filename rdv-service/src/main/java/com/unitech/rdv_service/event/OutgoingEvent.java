package com.unitech.rdv_service.event;

/** Événement interne Spring : déclenché dans la transaction, publié sur RabbitMQ après le commit. */
public record OutgoingEvent(String routingKey, RendezVousEvent payload) {
}
