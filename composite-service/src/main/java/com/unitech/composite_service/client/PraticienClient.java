package com.unitech.composite_service.client;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import com.unitech.composite_service.exception.ApiException;

@Component
public class PraticienClient {

    private final RestClient restClient;

    public PraticienClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public Optional<PraticienInfo> trouver(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("http://praticien-service/praticiens/{id}", id)
                    .retrieve()
                    .body(PraticienInfo.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Praticiens indisponible", e);
        }
    }

    public List<CreneauInfo> creneaux(Long praticienId) {
        UriComponentsBuilder uri = UriComponentsBuilder.fromUriString("http://praticien-service/creneaux");
        if (praticienId != null) {
            uri.queryParam("praticienId", praticienId);
        }
        URI cible = uri.build().toUri();
        try {
            List<CreneauInfo> reponse = restClient.get().uri(cible).retrieve()
                    .body(new ParameterizedTypeReference<List<CreneauInfo>>() { });
            return reponse == null ? List.of() : reponse;
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Praticiens indisponible", e);
        }
    }
}
