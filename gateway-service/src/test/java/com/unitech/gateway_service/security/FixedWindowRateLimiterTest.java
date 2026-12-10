package com.unitech.gateway_service.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

class FixedWindowRateLimiterTest {

    @Test
    void auDelaDuQuotaLaRequeteEstRefuseePuisAutoriseeApresLaFenetre() {
        AtomicLong horloge = new AtomicLong(0);
        FixedWindowRateLimiter limiter = new FixedWindowRateLimiter(2, 60_000, horloge::get);

        assertThat(limiter.tryAcquire("u1")).isTrue();
        assertThat(limiter.tryAcquire("u1")).isTrue();
        assertThat(limiter.tryAcquire("u1")).isFalse();
        assertThat(limiter.retryAfterSeconds("u1")).isPositive();

        assertThat(limiter.tryAcquire("u2")).isTrue();

        horloge.set(60_001);
        assertThat(limiter.tryAcquire("u1")).isTrue();
    }
}
