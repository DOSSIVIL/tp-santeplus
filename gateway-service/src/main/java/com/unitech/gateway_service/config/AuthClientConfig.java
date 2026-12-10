package com.unitech.gateway_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AuthClientConfig {

    @Bean
    @LoadBalanced
    RestTemplate authRestTemplate() {
        return new RestTemplate();
    }
}
