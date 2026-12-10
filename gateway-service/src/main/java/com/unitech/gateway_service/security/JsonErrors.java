package com.unitech.gateway_service.security;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.HttpServletResponse;

/** Écriture d'erreurs JSON depuis les filtres servlet (même format que les services). */
final class JsonErrors {

    private JsonErrors() {
    }

    static void ecrire(HttpServletResponse response, int status, String erreur, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status
                + ",\"erreur\":\"" + echapper(erreur) + "\",\"message\":\"" + echapper(message)
                + "\",\"details\":[]}");
    }

    private static String echapper(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
}
