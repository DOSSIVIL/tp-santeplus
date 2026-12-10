package com.unitech.notification_service.sender;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.unitech.notification_service.config.FcmProperties;

/** Vrai envoi via Firebase Cloud Messaging (santeplus.fcm.enabled=true). */
@Component
@ConditionalOnProperty(name = "santeplus.fcm.enabled", havingValue = "true")
public class FcmPushSender implements PushSender {

    private static final Logger log = LoggerFactory.getLogger(FcmPushSender.class);

    private final FirebaseApp app;

    public FcmPushSender(FcmProperties properties) throws IOException {
        String chemin = properties.getCredentialsFile();
        if (chemin == null || chemin.isBlank()) {
            throw new IllegalStateException(
                    "santeplus.fcm.credentials-file (FCM_CREDENTIALS_FILE) est obligatoire quand FCM est activé");
        }
        try (InputStream in = new FileInputStream(chemin)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(in))
                    .build();
            this.app = FirebaseApp.getApps().isEmpty() ? FirebaseApp.initializeApp(options) : FirebaseApp.getInstance();
        }
        log.info("Firebase initialisé avec le compte de service {}", chemin);
    }

    @Override
    public String envoyer(String deviceToken, String titre, String corps, Map<String, String> data) throws Exception {
        if (deviceToken == null || deviceToken.isBlank()) {
            throw new IllegalStateException("santeplus.fcm.test-device-token (FCM_TEST_DEVICE_TOKEN) non configuré");
        }
        Message.Builder builder = Message.builder()
                .setToken(deviceToken)
                .setNotification(Notification.builder().setTitle(titre).setBody(corps).build());
        data.forEach(builder::putData);
        String messageId = FirebaseMessaging.getInstance(app).send(builder.build());
        log.info("[PUSH FCM] message envoyé, id={}", messageId);
        return messageId;
    }
}
