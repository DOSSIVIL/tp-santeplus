package com.unitech.gateway_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.unitech.gateway_service.security.FixedWindowRateLimiter;

@Configuration
public class RateLimitConfig {

    @Bean
    public FixedWindowRateLimiter reservationRateLimiter(GatewayProperties properties) {
        GatewayProperties.RateLimit rl = properties.getRateLimit();
        return new FixedWindowRateLimiter(rl.getReservationMax(), rl.getWindowSeconds() * 1000L,
                System::currentTimeMillis);
    }
}
