package com.unitech.gateway_service.security;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authentification (JWT Bearer) et autorisation par rôle. Les routes publiques sont /auth/login et /actuator.
 * Après contrôle, l'identité vérifiée est transmise aux services par les en-têtes X-User-*.
 */
@Component
@Order(20)
public class JwtAuthFilter extends OncePerRequestFilter {

    public static final String USER_ATTRIBUTE = "santeplus.user";

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            chain.doFilter(request, response);
            return;
        }
        // Refuse les chemins ambigus (traversée, encodages) avant toute décision d'autorisation
        if (path.contains("..") || path.contains("//") || path.contains(";") || path.contains("%")) {
            JsonErrors.ecrire(response, 400, "Bad Request", "Chemin invalide");
            return;
        }
        if (estPublic(path, method)) {
            chain.doFilter(new UserHeadersRequest(request, Map.of()), response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            JsonErrors.ecrire(response, 401, "Unauthorized", "Authentification requise");
            return;
        }
        Optional<AuthenticatedUser> user = jwtService.verifier(authorization.substring(7).trim());
        if (user.isEmpty()) {
            JsonErrors.ecrire(response, 401, "Unauthorized", "Jeton invalide ou expiré");
            return;
        }
        if (!AccessPolicy.autorise(user.get(), method, path, request.getParameter("praticienId"))) {
            JsonErrors.ecrire(response, 403, "Forbidden", "Accès refusé pour le rôle " + user.get().role());
            return;
        }

        request.setAttribute(USER_ATTRIBUTE, user.get());
        Map<String, String> imposes = new LinkedHashMap<>();
        imposes.put(UserHeadersRequest.HEADER_NAME, user.get().username());
        imposes.put(UserHeadersRequest.HEADER_ROLE, user.get().role());
        if (user.get().patientId() != null) {
            imposes.put(UserHeadersRequest.HEADER_PATIENT, String.valueOf(user.get().patientId()));
        }
        if (user.get().praticienId() != null) {
            imposes.put(UserHeadersRequest.HEADER_PRATICIEN, String.valueOf(user.get().praticienId()));
        }
        chain.doFilter(new UserHeadersRequest(request, imposes), response);
    }

    private boolean estPublic(String path, String method) {
        return ("POST".equalsIgnoreCase(method) && path.equals("/auth/login")) || path.startsWith("/actuator");
    }
}
