package com.unitech.notification_service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Paramètres FCM de test (voir README). Par défaut : envoi simulé, aucun compte Firebase requis. */
@Component
@ConfigurationProperties(prefix = "santeplus.fcm")
public class FcmProperties {

    /** true = vrai envoi via Firebase Cloud Messaging ; false = push simulé dans les logs. */
    private boolean enabled = false;

    /** Chemin du fichier JSON de compte de service Firebase. */
    private String credentialsFile = "";

    /** Jeton (registration token) de l'appareil de test. */
    private String testDeviceToken = "";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getCredentialsFile() { return credentialsFile; }
    public void setCredentialsFile(String credentialsFile) { this.credentialsFile = credentialsFile; }
    public String getTestDeviceToken() { return testDeviceToken; }
    public void setTestDeviceToken(String testDeviceToken) { this.testDeviceToken = testDeviceToken; }
}
