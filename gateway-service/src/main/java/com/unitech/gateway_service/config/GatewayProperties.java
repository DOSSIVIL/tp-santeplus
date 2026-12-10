package com.unitech.gateway_service.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Paramètres de sécurité de la passerelle (préfixe "santeplus" dans application.properties). */
@Component
@ConfigurationProperties(prefix = "santeplus")
public class GatewayProperties {

    private final Jwt jwt = new Jwt();
    private final Cors cors = new Cors();
    private final RateLimit rateLimit = new RateLimit();
    private List<User> users = new ArrayList<>();

    public Jwt getJwt() { return jwt; }
    public Cors getCors() { return cors; }
    public RateLimit getRateLimit() { return rateLimit; }
    public List<User> getUsers() { return users; }
    public void setUsers(List<User> users) { this.users = users; }

    public static class Jwt {
        /** Clé HMAC-SHA256 : 32 caractères minimum. */
        private String secret = "";
        private long expirationMinutes = 120;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMinutes() { return expirationMinutes; }
        public void setExpirationMinutes(long expirationMinutes) { this.expirationMinutes = expirationMinutes; }
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:4200"));

        public List<String> getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class RateLimit {
        /** Nombre maximum de réservations (POST /rendez-vous) par utilisateur et par fenêtre. */
        private int reservationMax = 10;
        private long windowSeconds = 60;

        public int getReservationMax() { return reservationMax; }
        public void setReservationMax(int reservationMax) { this.reservationMax = reservationMax; }
        public long getWindowSeconds() { return windowSeconds; }
        public void setWindowSeconds(long windowSeconds) { this.windowSeconds = windowSeconds; }
    }

    /** Comptes de démonstration (en mémoire). Les comptes créés sont vérifiés par leur service métier. */
    public static class User {
        private String username;
        private String password;
        private String role;
        private Long patientId;
        private Long praticienId;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public Long getPatientId() { return patientId; }
        public void setPatientId(Long patientId) { this.patientId = patientId; }
        public Long getPraticienId() { return praticienId; }
        public void setPraticienId(Long praticienId) { this.praticienId = praticienId; }
    }
}
