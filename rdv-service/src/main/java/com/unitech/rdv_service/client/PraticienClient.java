package com.unitech.rdv_service.client;

import java.util.Optional;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.unitech.rdv_service.exception.ApiException;

/** Appel REST synchrone vers le service Praticiens, via le nom Eureka "praticien-service". */
@Component
public class PraticienClient {

    private final RestClient restClient;

    public PraticienClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public Optional<CreneauInfo> trouverCreneau(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("http://praticien-service/creneaux/{id}", id)
                    .retrieve()
                    .body(CreneauInfo.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Praticiens indisponible : réservation impossible pour le moment", e);
        }
    }
}
