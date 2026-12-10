package com.unitech.gateway_service.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.unitech.gateway_service.config.GatewayProperties;

/** Authentification de démonstration : comptes en mémoire (voir application.properties). */
@RestController
@RequestMapping("/auth")
public class AuthController {

    public record LoginRequest(String username, String password, String role) {
    }

    public record LoginResponse(String token, String username, String role, Long patientId, Long praticienId,
            Instant expiresAt) {
    }

    record LoginVerification(String username, String password) {
    }

    record RemoteAccount(boolean authenticated, Long id, String username, String nom, String prenom) {
    }

    private final GatewayProperties properties;
    private final JwtService jwtService;
    private final RestTemplate authRestTemplate;

    public AuthController(GatewayProperties properties, JwtService jwtService, RestTemplate authRestTemplate) {
        this.properties = properties;
        this.jwtService = jwtService;
        this.authRestTemplate = authRestTemplate;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<GatewayProperties.User> compte = properties.getUsers().stream()
                .filter(u -> u.getUsername() != null && u.getUsername().equals(request.username()))
                .filter(u -> request.role() == null || request.role().isBlank()
                        || u.getRole() != null && u.getRole().equalsIgnoreCase(request.role()))
                .filter(u -> motDePasseValide(u.getPassword(), request.password()))
                .findFirst();
        if (compte.isPresent()) {
            GatewayProperties.User u = compte.get();
            return ResponseEntity.ok(reponse(u.getUsername(), u.getRole(), u.getPatientId(), u.getPraticienId()));
        }

        String role = request.role() == null ? "" : request.role().trim().toUpperCase(Locale.ROOT);
        if ("PATIENT".equals(role) || "PRATICIEN".equals(role)) {
            RemoteAccount account = verifierCompte(role, request.username(), request.password());
            if (account.authenticated()) {
                return ResponseEntity.ok(reponse(account.username(), role,
                        "PATIENT".equals(role) ? account.id() : null,
                        "PRATICIEN".equals(role) ? account.id() : null));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "status", 401, "erreur", "Unauthorized", "message", "Identifiants invalides"));
    }

    private RemoteAccount verifierCompte(String role, String username, String password) {
        String service = "PATIENT".equals(role) ? "patient-service" : "praticien-service";
        try {
            RemoteAccount account = authRestTemplate.postForObject(
                    "http://" + service + "/internal/authenticate",
                    new LoginVerification(username, password), RemoteAccount.class);
            if (account == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Réponse invalide du service d'authentification");
            }
            return account;
        } catch (RestClientException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service d'authentification temporairement indisponible", e);
        }
    }

    private LoginResponse reponse(String username, String role, Long patientId, Long praticienId) {
        String token = jwtService.creerToken(username, role, patientId, praticienId);
        return new LoginResponse(token, username, role, patientId, praticienId,
                jwtService.expiration(Instant.now()));
    }

    private boolean motDePasseValide(String attendu, String fourni) {
        if (attendu == null || fourni == null) {
            return false;
        }
        return MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8), fourni.getBytes(StandardCharsets.UTF_8));
    }
}
