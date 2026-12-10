package com.unitech.rdv_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import com.unitech.rdv_service.client.CreneauInfo;
import com.unitech.rdv_service.client.PatientClient;
import com.unitech.rdv_service.client.PatientInfo;
import com.unitech.rdv_service.client.PraticienClient;
import com.unitech.rdv_service.client.PraticienInfo;
import com.unitech.rdv_service.dto.ReservationRequest;
import com.unitech.rdv_service.exception.ApiException;
import com.unitech.rdv_service.repository.RendezVousRepository;

class RendezVousServiceTest {

    private PatientClient patientClient;
    private PraticienClient praticienClient;
    private RendezVousWriter writer;
    private RendezVousRepository repository;
    private RendezVousService service;

    private final PatientInfo patientActif = new PatientInfo(1L, "Martin", "Alice", "alice@example.test", "ACTIF");
    private final PatientInfo patientInactif = new PatientInfo(2L, "Lefevre", "Bruno", "bruno@example.test", "INACTIF");
    private final CreneauInfo creneau = new CreneauInfo(1L, LocalDate.now().plusDays(1), LocalTime.of(9, 0), 1L,
            new PraticienInfo(1L, "Dubois", "Claire", "Médecine générale", "Paris"));

    @BeforeEach
    void init() {
        patientClient = mock(PatientClient.class);
        praticienClient = mock(PraticienClient.class);
        writer = mock(RendezVousWriter.class);
        repository = mock(RendezVousRepository.class);
        service = new RendezVousService(patientClient, praticienClient, writer, repository);
    }

    private HttpStatus statutDe(Runnable action) {
        try {
            action.run();
        } catch (ApiException e) {
            return e.getStatus();
        }
        return null;
    }

    @Test
    void patientInactifEstRefuseAvec422() {
        when(patientClient.trouver(2L)).thenReturn(Optional.of(patientInactif));

        HttpStatus statut = statutDe(() -> service.reserver(new ReservationRequest(2L, 1L), null, null));

        assertThat(statut).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        verify(writer, never()).creerConfirme(any(), any());
    }

    @Test
    void patientInconnuDonne404() {
        when(patientClient.trouver(99L)).thenReturn(Optional.empty());

        assertThat(statutDe(() -> service.reserver(new ReservationRequest(99L, 1L), null, null)))
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void creneauInconnuDonne404() {
        when(patientClient.trouver(1L)).thenReturn(Optional.of(patientActif));
        when(praticienClient.trouverCreneau(77L)).thenReturn(Optional.empty());

        assertThat(statutDe(() -> service.reserver(new ReservationRequest(1L, 77L), null, null)))
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void creneauDejaReserveDonne409SansEcrire() {
        when(patientClient.trouver(1L)).thenReturn(Optional.of(patientActif));
        when(praticienClient.trouverCreneau(1L)).thenReturn(Optional.of(creneau));
        when(repository.existsByCreneauActifId(1L)).thenReturn(true);

        assertThat(statutDe(() -> service.reserver(new ReservationRequest(1L, 1L), null, null)))
                .isEqualTo(HttpStatus.CONFLICT);
        verify(writer, never()).creerConfirme(any(), any());
    }

    @Test
    void violationDeContrainteSurAutreInstanceDonne409() {
        when(patientClient.trouver(1L)).thenReturn(Optional.of(patientActif));
        when(praticienClient.trouverCreneau(1L)).thenReturn(Optional.of(creneau));
        when(repository.existsByCreneauActifId(1L)).thenReturn(false);
        when(writer.creerConfirme(any(), any())).thenThrow(new DataIntegrityViolationException("uk_rdv_creneau_actif"));

        assertThat(statutDe(() -> service.reserver(new ReservationRequest(1L, 1L), null, null)))
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void unPatientNePeutPasReserverPourUnAutre() {
        assertThatThrownBy(() -> service.reserver(new ReservationRequest(2L, 1L), "PATIENT", 1L))
                .isInstanceOfSatisfying(ApiException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.FORBIDDEN));
    }
}
