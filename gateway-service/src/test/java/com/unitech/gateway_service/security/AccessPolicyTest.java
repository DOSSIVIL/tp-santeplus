package com.unitech.gateway_service.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AccessPolicyTest {

    private final AuthenticatedUser patient1 = new AuthenticatedUser("patient1", "PATIENT", 1L);
    private final AuthenticatedUser praticien1 = new AuthenticatedUser("docteur1", "PRATICIEN", null, 1L);
    private final AuthenticatedUser secretariat = new AuthenticatedUser("secretariat", "SECRETARIAT", null);

    @Test
    void lePatientVoitSonTableauDeBordMaisPasCeluiDesAutres() {
        assertThat(AccessPolicy.autorise(patient1, "GET", "/dashboard/1")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "GET", "/dashboard/1/historique")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "GET", "/dashboard/2")).isFalse();
    }

    @Test
    void lePatientNeVoitQueSaPropreFiche() {
        assertThat(AccessPolicy.autorise(patient1, "GET", "/patients/1")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "GET", "/patients/2")).isFalse();
        assertThat(AccessPolicy.autorise(patient1, "GET", "/patients")).isFalse();
        assertThat(AccessPolicy.autorise(patient1, "POST", "/patients")).isFalse();
    }

    @Test
    void lePatientPeutReserverEtAnnulerMaisPasModifierLeCatalogue() {
        assertThat(AccessPolicy.autorise(patient1, "POST", "/rendez-vous")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "POST", "/rendez-vous/5/annulation")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "GET", "/disponibilites")).isTrue();
        assertThat(AccessPolicy.autorise(patient1, "POST", "/praticiens")).isFalse();
        assertThat(AccessPolicy.autorise(patient1, "POST", "/praticiens/1/creneaux")).isFalse();
    }

    @Test
    void lesNotificationsSontReserveesAuSecretariat() {
        assertThat(AccessPolicy.autorise(patient1, "GET", "/notifications")).isFalse();
        assertThat(AccessPolicy.autorise(secretariat, "GET", "/notifications")).isTrue();
    }

    @Test
    void lePraticienNeGereQueSesCreneauxEtNeVoitQueSesRendezVous() {
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/praticiens/1")).isTrue();
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/praticiens/2")).isFalse();
        assertThat(AccessPolicy.autorise(praticien1, "POST", "/praticiens/1/creneaux")).isTrue();
        assertThat(AccessPolicy.autorise(praticien1, "POST", "/praticiens/2/creneaux")).isFalse();
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/rendez-vous/praticien/1")).isTrue();
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/rendez-vous/praticien/2")).isFalse();
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/disponibilites", "1")).isTrue();
        assertThat(AccessPolicy.autorise(praticien1, "GET", "/disponibilites", "2")).isFalse();
        assertThat(AccessPolicy.autorise(praticien1, "POST", "/rendez-vous")).isFalse();
    }

    @Test
    void leSecretariatAAccesATout() {
        assertThat(AccessPolicy.autorise(secretariat, "GET", "/patients")).isTrue();
        assertThat(AccessPolicy.autorise(secretariat, "POST", "/praticiens")).isTrue();
    }
}
