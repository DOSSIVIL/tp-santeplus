package com.unitech.gateway_service.config;

import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * Routage : le client (Angular) ne contacte que la passerelle, qui redirige vers le bon microservice
 * en le localisant par son nom dans Eureka (lb("nom-du-service")) : aucune adresse codée en dur.
 */
@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouterFunction<ServerResponse> gatewayRoutes() {
        return route("patient_service")
                .route(path("/patients/**"), http())
                .filter(lb("patient-service"))
                .build()

                .and(route("praticien_service")
                        .route(path("/praticiens/**").or(path("/creneaux/**")), http())
                        .filter(lb("praticien-service"))
                        .build())

                .and(route("rdv_service")
                        .route(path("/rendez-vous/**"), http())
                        .filter(lb("rdv-service"))
                        .build())

                .and(route("composite_service")
                        .route(path("/dashboard/**").or(path("/disponibilites/**")), http())
                        .filter(lb("composite-service"))
                        .build())

                .and(route("notification_service")
                        .route(path("/notifications/**"), http())
                        .filter(lb("notification-service"))
                        .build());
    }
}
