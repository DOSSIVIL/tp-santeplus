package com.unitech.notification_service.exception;

import java.time.Instant;
import java.util.List;

/** Corps JSON renvoyé pour toutes les erreurs de l'API. */
public record ApiError(Instant timestamp, int status, String erreur, String message, List<String> details) {

    public static ApiError of(int status, String erreur, String message, List<String> details) {
        return new ApiError(Instant.now(), status, erreur, message, details);
    }
}
