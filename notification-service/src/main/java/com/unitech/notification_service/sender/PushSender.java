package com.unitech.notification_service.sender;

import java.util.Map;

/** Envoi d'une notification mobile. Deux implémentations : FCM réel ou simulée. */
public interface PushSender {

    /** @return un identifiant/descriptif de l'envoi (id de message FCM, ou "simulé"). */
    String envoyer(String deviceToken, String titre, String corps, Map<String, String> data) throws Exception;
}
