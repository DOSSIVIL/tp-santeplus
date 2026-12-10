package com.unitech.gateway_service.security;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.unitech.gateway_service.config.GatewayProperties;

/** Émission et vérification des jetons JWT (HS256). */
@Component
public class JwtService {

    private final byte[] secret;
    private final Duration validite;

    public JwtService(GatewayProperties properties) {
        this.secret = properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException(
                    "santeplus.jwt.secret (JWT_SECRET) doit contenir au moins 32 caractères");
        }
        this.validite = Duration.ofMinutes(properties.getJwt().getExpirationMinutes());
    }

    public Instant expiration(Instant emission) {
        return emission.plus(validite);
    }

    public String creerToken(String username, String role, Long patientId) {
        return creerToken(username, role, patientId, null);
    }

    public String creerToken(String username, String role, Long patientId, Long praticienId) {
        Instant maintenant = Instant.now();
        JWTClaimsSet.Builder claims = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("role", role)
                .issueTime(Date.from(maintenant))
                .expirationTime(Date.from(expiration(maintenant)));
        if (patientId != null) {
            claims.claim("patientId", patientId);
        }
        if (praticienId != null) {
            claims.claim("praticienId", praticienId);
        }
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims.build());
            jwt.sign(new MACSigner(secret));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Impossible de signer le jeton", e);
        }
    }

    /** @return l'utilisateur si le jeton est bien signé et non expiré, sinon vide. */
    public Optional<AuthenticatedUser> verifier(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm())) {
                return Optional.empty();
            }
            if (!jwt.verify(new MACVerifier(secret))) {
                return Optional.empty();
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date exp = claims.getExpirationTime();
            if (exp == null || exp.before(new Date())) {
                return Optional.empty();
            }
            String role = claims.getStringClaim("role");
            if (claims.getSubject() == null || role == null) {
                return Optional.empty();
            }
            return Optional.of(new AuthenticatedUser(claims.getSubject(), role,
                    claims.getLongClaim("patientId"), claims.getLongClaim("praticienId")));
        } catch (ParseException | JOSEException e) {
            return Optional.empty();
        }
    }
}
