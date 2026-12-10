package com.unitech.patient_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.unitech.patient_service.dto.PatientCreateRequest;
import com.unitech.patient_service.model.Patient;
import com.unitech.patient_service.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository repository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private PatientService service;

    @BeforeEach
    void setUp() {
        service = new PatientService(repository, passwordEncoder);
    }

    @Test
    void creationStockeUnHashEtPermetLaConnexionAvecLesIdentifiants() {
        when(repository.existsByUsernameIgnoreCase("nouveau.patient")).thenReturn(false);
        when(repository.saveAndFlush(any(Patient.class))).thenAnswer(invocation -> {
            Patient patient = invocation.getArgument(0);
            patient.setId(12L);
            return patient;
        });

        service.creer(new PatientCreateRequest("Diallo", "Nadia", LocalDate.of(1992, 4, 3),
                "0600000000", "nadia@example.test", null, "Nouveau.Patient", "motdepasse123"));

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(repository).saveAndFlush(captor.capture());
        Patient stored = captor.getValue();
        assertThat(stored.getUsername()).isEqualTo("nouveau.patient");
        assertThat(stored.getPasswordHash()).isNotEqualTo("motdepasse123");
        assertThat(passwordEncoder.matches("motdepasse123", stored.getPasswordHash())).isTrue();

        when(repository.findByUsernameIgnoreCase("nouveau.patient")).thenReturn(Optional.of(stored));
        assertThat(service.authentifier("Nouveau.Patient", "motdepasse123").authenticated()).isTrue();
        assertThat(service.authentifier("Nouveau.Patient", "incorrect").authenticated()).isFalse();
    }
}
