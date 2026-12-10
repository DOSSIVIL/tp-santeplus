package com.unitech.praticien_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.unitech.praticien_service.dto.PraticienCreateRequest;
import com.unitech.praticien_service.model.Praticien;
import com.unitech.praticien_service.repository.CreneauRepository;
import com.unitech.praticien_service.repository.PraticienRepository;

@ExtendWith(MockitoExtension.class)
class PraticienServiceTest {

    @Mock
    private PraticienRepository praticiens;

    @Mock
    private CreneauRepository creneaux;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private PraticienService service;

    @BeforeEach
    void setUp() {
        service = new PraticienService(praticiens, creneaux, passwordEncoder);
    }

    @Test
    void creationStockeUnHashEtPermetLaConnexionAvecLesIdentifiants() {
        when(praticiens.existsByUsernameIgnoreCase("docteur")).thenReturn(false);
        when(praticiens.saveAndFlush(any(Praticien.class))).thenAnswer(invocation -> {
            Praticien praticien = invocation.getArgument(0);
            praticien.setId(7L);
            return praticien;
        });

        service.creer(new PraticienCreateRequest("Moreau", "Samir", "Cardiologie", "Site Lyon",
                "Docteur", "motdepasse123"));

        ArgumentCaptor<Praticien> captor = ArgumentCaptor.forClass(Praticien.class);
        verify(praticiens).saveAndFlush(captor.capture());
        Praticien stored = captor.getValue();
        assertThat(stored.getUsername()).isEqualTo("docteur");
        assertThat(stored.getPasswordHash()).isNotEqualTo("motdepasse123");
        assertThat(passwordEncoder.matches("motdepasse123", stored.getPasswordHash())).isTrue();

        when(praticiens.findByUsernameIgnoreCase("docteur")).thenReturn(Optional.of(stored));
        assertThat(service.authentifier("Docteur", "motdepasse123").authenticated()).isTrue();
        assertThat(service.authentifier("Docteur", "incorrect").authenticated()).isFalse();
    }
}
