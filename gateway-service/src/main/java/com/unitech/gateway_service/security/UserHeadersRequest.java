package com.unitech.gateway_service.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

/**
 * Remplace les en-têtes d'identité X-User-* par ceux issus du JWT vérifié. Tout en-tête de ce type envoyé
 * par le client est supprimé : impossible d'usurper un autre patient.
 */
class UserHeadersRequest extends HttpServletRequestWrapper {

    static final String HEADER_NAME = "X-User-Name";
    static final String HEADER_ROLE = "X-User-Role";
    static final String HEADER_PATIENT = "X-Patient-Id";
    static final String HEADER_PRATICIEN = "X-Praticien-Id";

    private static final List<String> GERES = List.of(HEADER_NAME, HEADER_ROLE, HEADER_PATIENT, HEADER_PRATICIEN);

    private final Map<String, String> imposes;

    UserHeadersRequest(HttpServletRequest request, Map<String, String> imposes) {
        super(request);
        this.imposes = imposes;
    }

    private static boolean estGere(String nom) {
        return nom != null && GERES.stream().anyMatch(g -> g.equalsIgnoreCase(nom));
    }

    private String valeurImposee(String nom) {
        return imposes.entrySet().stream()
                .filter(e -> e.getKey().equalsIgnoreCase(nom))
                .map(Map.Entry::getValue)
                .findFirst().orElse(null);
    }

    @Override
    public String getHeader(String name) {
        return estGere(name) ? valeurImposee(name) : super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if (!estGere(name)) {
            return super.getHeaders(name);
        }
        String v = valeurImposee(name);
        return v == null ? Collections.emptyEnumeration() : Collections.enumeration(List.of(v));
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        List<String> noms = new ArrayList<>();
        Enumeration<String> originaux = super.getHeaderNames();
        while (originaux != null && originaux.hasMoreElements()) {
            String n = originaux.nextElement();
            if (!estGere(n)) {
                noms.add(n);
            }
        }
        noms.addAll(imposes.keySet());
        return Collections.enumeration(noms);
    }
}
