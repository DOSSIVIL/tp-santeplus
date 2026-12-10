package com.unitech.notification_service.sender;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Actif par défaut (santeplus.fcm.enabled=false) : écrit le push dans les logs. */
@Component
@ConditionalOnProperty(name = "santeplus.fcm.enabled", havingValue = "false", matchIfMissing = true)
public class SimulatedPushSender implements PushSender {

    private static final Logger log = LoggerFactory.getLogger(SimulatedPushSender.class);

    @Override
    public String envoyer(String deviceToken, String titre, String corps, Map<String, String> data) {
        log.info("[PUSH FCM SIMULÉ] appareil={} titre=\"{}\" message=\"{}\" data={}",
                deviceToken == null || deviceToken.isBlank() ? "(non configuré)" : deviceToken, titre, corps, data);
        return "simulé";
    }
}
