package com.unitech.gateway_service.security;

public record AuthenticatedUser(String username, String role, Long patientId, Long praticienId) {

    public static final String ROLE_PATIENT = "PATIENT";
    public static final String ROLE_PRATICIEN = "PRATICIEN";
    public static final String ROLE_SECRETARIAT = "SECRETARIAT";

    public AuthenticatedUser(String username, String role, Long patientId) {
        this(username, role, patientId, null);
    }

    public boolean isPatient() {
        return ROLE_PATIENT.equals(role);
    }

    public boolean isPraticien() {
        return ROLE_PRATICIEN.equals(role);
    }

    public boolean isSecretariat() {
        return ROLE_SECRETARIAT.equals(role);
    }
}
