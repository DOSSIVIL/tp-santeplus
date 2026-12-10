package com.unitech.composite_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * RestClient "load balanced" : les URLs http://nom-du-service/... sont résolues via Eureka
 * (aucune adresse codée en dur). Des délais maximum évitent qu'une panne bloque l'appelant.
 */
@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(4000);
        return RestClient.builder().requestFactory(factory);
    }

    /**
     * Builder "normal" (sans répartition de charge), utilisé par défaut, notamment par le client
     * Eureka pour s'inscrire sur http://localhost:8761. Sans lui, Eureka prendrait le builder
     * load balanced et chercherait un service nommé "localhost" : l'inscription échouerait.
     */
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
