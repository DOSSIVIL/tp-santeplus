package com.unitech.gateway_service.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.unitech.gateway_service.config.GatewayProperties;

class JwtServiceTest {

    private JwtService service(String secret, long minutes) {
        GatewayProperties p = new GatewayProperties();
        p.getJwt().setSecret(secret);
        p.getJwt().setExpirationMinutes(minutes);
        return new JwtService(p);
    }

    private static final String SECRET = "un-secret-de-test-assez-long-pour-hs256-0123456789";

    @Test
    void unJetonValideEstAccepteAvecSesInformations() {
        JwtService jwt = service(SECRET, 60);
        String token = jwt.creerToken("patient1", "PATIENT", 1L);

        AuthenticatedUser user = jwt.verifier(token).orElseThrow();

        assertThat(user.username()).isEqualTo("patient1");
        assertThat(user.role()).isEqualTo("PATIENT");
        assertThat(user.patientId()).isEqualTo(1L);
    }

    @Test
    void unJetonSigneAvecUneAutreCleEstRefuse() {
        String token = service("une-autre-cle-de-test-tres-longue-9876543210abcdef", 60)
                .creerToken("patient1", "PATIENT", 1L);

        assertThat(service(SECRET, 60).verifier(token)).isEmpty();
    }

    @Test
    void unJetonExpireEstRefuse() {
        JwtService jwt = service(SECRET, -1);
        String token = jwt.creerToken("patient1", "PATIENT", 1L);

        assertThat(jwt.verifier(token)).isEmpty();
    }

    @Test
    void unJetonPraticienConserveSonIdentifiantDeProfil() {
        JwtService jwt = service(SECRET, 60);
        String token = jwt.creerToken("docteur1", "PRATICIEN", null, 7L);

        AuthenticatedUser user = jwt.verifier(token).orElseThrow();

        assertThat(user.role()).isEqualTo("PRATICIEN");
        assertThat(user.praticienId()).isEqualTo(7L);
        assertThat(user.patientId()).isNull();
    }

    @Test
    void unTexteQuelconqueEstRefuse() {
        assertThat(service(SECRET, 60).verifier("pas-un-jwt")).isEmpty();
    }

    @Test
    void uneCleTropCourteEstRefuseAuDemarrage() {
        assertThatThrownBy(() -> service("court", 60)).isInstanceOf(IllegalStateException.class);
    }
}
