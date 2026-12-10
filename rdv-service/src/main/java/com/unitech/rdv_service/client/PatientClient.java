package com.unitech.rdv_service.client;

import java.util.Optional;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.unitech.rdv_service.exception.ApiException;

/** Appel REST synchrone vers le service Patients, via le nom Eureka "patient-service". */
@Component
public class PatientClient {

    private final RestClient restClient;

    public PatientClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public Optional<PatientInfo> trouver(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("http://patient-service/patients/{id}", id)
                    .retrieve()
                    .body(PatientInfo.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw ApiException.unavailable("Service Patients indisponible : réservation impossible pour le moment", e);
        }
    }
}
