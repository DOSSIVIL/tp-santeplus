package com.unitech.notification_service.sender;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Courriel simulé : le message est écrit dans les logs (aucun serveur SMTP requis). */
@Component
public class CourrielSimuleSender {

    private static final Logger log = LoggerFactory.getLogger(CourrielSimuleSender.class);

    public void envoyer(String destinataire, String objet, String contenu) {
        log.info("[COURRIEL SIMULÉ] à={} objet=\"{}\"\n{}", destinataire, objet, contenu);
    }
}
