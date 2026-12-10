package com.unitech.gateway_service.security;

import java.io.IOException;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Limite de débit sur la réservation (POST /rendez-vous) : HTTP 429 au-delà du quota par utilisateur. */
@Component
@Order(30)
public class RateLimitFilter extends OncePerRequestFilter {

    private final FixedWindowRateLimiter limiter;

    public RateLimitFilter(FixedWindowRateLimiter reservationRateLimiter) {
        this.limiter = reservationRateLimiter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (estReservation(request)) {
            Object user = request.getAttribute(JwtAuthFilter.USER_ATTRIBUTE);
            String cle = user instanceof AuthenticatedUser u ? u.username() : request.getRemoteAddr();
            if (!limiter.tryAcquire(cle)) {
                response.setHeader("Retry-After", String.valueOf(limiter.retryAfterSeconds(cle)));
                JsonErrors.ecrire(response, 429, "Too Many Requests",
                        "Trop de réservations : veuillez réessayer dans quelques instants");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private boolean estReservation(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "POST".equalsIgnoreCase(request.getMethod()) && (path.equals("/rendez-vous") || path.equals("/rendez-vous/"));
    }
}
