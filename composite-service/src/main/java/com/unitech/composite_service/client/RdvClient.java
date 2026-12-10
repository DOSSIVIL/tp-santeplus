package com.unitech.composite_service.client;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.unitech.composite_service.exception.ApiException;

@Component
public class RdvClient {

    private final RestClient restClient;

    public RdvClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public List<RdvInfo> lister(Long patientId, String statut, LocalDate du, LocalDate au) {
        UriComponentsBuilder uri = UriComponentsBuilder.fromUriString("http://rdv-service/rendez-vous");
        if (patientId != null) {
            uri.queryParam("patientId", patientId);
        }
        if (statut != null) {
            uri.queryParam("statut", statut);
        }
        if (du != null) {
            uri.queryParam("du", du);
        }
        if (au != null) {
            uri.queryParam("au", au);
        }
        URI cible = uri.build().toUri();
        try {
            List<RdvInfo> reponse = restClient.get().uri(cible).retrieve()
                    .body(new ParameterizedTypeReference<List<RdvInfo>>() { });
            return reponse == null ? List.of() : reponse;
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Rendez-vous indisponible", e);
        }
    }

    public List<Long> creneauxOccupes() {
        try {
            List<Long> reponse = restClient.get().uri("http://rdv-service/rendez-vous/creneaux-occupes")
                    .retrieve().body(new ParameterizedTypeReference<List<Long>>() { });
            return reponse == null ? List.of() : reponse;
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Rendez-vous indisponible", e);
        }
    }
}
