package com.unitech.notification_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.unitech.notification_service.config.FcmProperties;
import com.unitech.notification_service.event.RendezVousEvent;
import com.unitech.notification_service.model.Notification;
import com.unitech.notification_service.repository.NotificationRepository;
import com.unitech.notification_service.sender.CourrielSimuleSender;
import com.unitech.notification_service.sender.PushSender;

class NotificationServiceTest {

    private NotificationRepository repository;
    private CourrielSimuleSender courriel;
    private PushSender push;
    private NotificationService service;

    @BeforeEach
    void init() {
        repository = mock(NotificationRepository.class);
        courriel = mock(CourrielSimuleSender.class);
        push = mock(PushSender.class);
        service = new NotificationService(repository, courriel, push, new FcmProperties());
    }

    private RendezVousEvent evenement(String eventId) {
        return new RendezVousEvent(eventId, "RendezVousConfirme", Instant.now(), 10L, 1L, "Martin", "Alice",
                "alice@example.test", 1L, 1L, "Dr Claire Dubois", LocalDate.now().plusDays(1), LocalTime.of(9, 0));
    }

    @Test
    void unEvenementRecuDeuxFoisNEnvoieQuUneSeuleNotification() throws Exception {
        when(repository.existsByEventId("evt-1")).thenReturn(false, true);

        boolean premier = service.traiter(evenement("evt-1"));
        boolean second = service.traiter(evenement("evt-1"));

        assertThat(premier).isTrue();
        assertThat(second).isFalse();
        verify(courriel, times(1)).envoyer(anyString(), anyString(), anyString());
        verify(push, times(1)).envoyer(any(), anyString(), anyString(), anyMap());
    }

    @Test
    void uneErreurPushNeBloquePasLeCourriel() throws Exception {
        when(repository.existsByEventId("evt-2")).thenReturn(false);
        when(push.envoyer(any(), anyString(), anyString(), anyMap())).thenThrow(new IllegalStateException("FCM HS"));

        boolean traite = service.traiter(evenement("evt-2"));

        assertThat(traite).isTrue();
        verify(courriel, times(1)).envoyer(anyString(), anyString(), anyString());
        verify(repository, times(1)).saveAndFlush(any(Notification.class));
    }

    @Test
    void unEvenementSansIdentifiantEstIgnore() {
        boolean traite = service.traiter(evenement(null));

        assertThat(traite).isFalse();
    }
}
