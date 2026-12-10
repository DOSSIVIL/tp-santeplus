package com.unitech.gateway_service.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestTemplate;

import com.unitech.gateway_service.config.GatewayProperties;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String SECRET = "un-secret-de-test-assez-long-pour-hs256-0123456789";

    @Mock
    private RestTemplate authRestTemplate;

    private AuthController controller;
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        GatewayProperties properties = new GatewayProperties();
        properties.getJwt().setSecret(SECRET);
        jwtService = new JwtService(properties);
        controller = new AuthController(properties, jwtService, authRestTemplate);
    }

    @Test
    void uneConnexionPraticienObtientSonIdentiteParLeServicePraticiens() {
        when(authRestTemplate.postForObject(
                eq("http://praticien-service/internal/authenticate"),
                any(AuthController.LoginVerification.class),
                eq(AuthController.RemoteAccount.class)))
                .thenReturn(new AuthController.RemoteAccount(true, 9L, "docteur", "Ali", "Nadia"));

        var response = controller.login(new AuthController.LoginRequest("docteur", "motdepasse123", "PRATICIEN"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        AuthController.LoginResponse login = (AuthController.LoginResponse) response.getBody();
        assertThat(login).isNotNull();
        assertThat(login.role()).isEqualTo("PRATICIEN");
        assertThat(login.praticienId()).isEqualTo(9L);
        assertThat(login.patientId()).isNull();
        assertThat(jwtService.verifier(login.token()).orElseThrow().praticienId()).isEqualTo(9L);
        verify(authRestTemplate).postForObject(
                eq("http://praticien-service/internal/authenticate"),
                any(AuthController.LoginVerification.class),
                eq(AuthController.RemoteAccount.class));
    }

    @Test
    void unMotDePasseIncorrectNeDelivrePasDeJeton() {
        when(authRestTemplate.postForObject(
                eq("http://patient-service/internal/authenticate"),
                any(AuthController.LoginVerification.class),
                eq(AuthController.RemoteAccount.class)))
                .thenReturn(new AuthController.RemoteAccount(false, null, null, null, null));

        var response = controller.login(new AuthController.LoginRequest("patient.cree", "incorrect", "PATIENT"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
