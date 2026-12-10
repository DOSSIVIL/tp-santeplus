package com.unitech.gateway_service.security;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/** Limiteur de débit à fenêtre fixe, par clé (utilisateur). Suffisant pour le TP ; en production : Redis. */
public class FixedWindowRateLimiter {

    private static final class Window {
        long debut;
        int compte;

        Window(long debut) {
            this.debut = debut;
        }
    }

    private final int max;
    private final long fenetreMs;
    private final LongSupplier horloge;
    private final Map<String, Window> fenetres = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(int max, long fenetreMs, LongSupplier horloge) {
        this.max = max;
        this.fenetreMs = fenetreMs;
        this.horloge = horloge;
    }

    /** @return true si la requête est autorisée, false si la limite est atteinte. */
    public boolean tryAcquire(String cle) {
        long maintenant = horloge.getAsLong();
        Window w = fenetres.computeIfAbsent(cle, k -> new Window(maintenant));
        synchronized (w) {
            if (maintenant - w.debut >= fenetreMs) {
                w.debut = maintenant;
                w.compte = 0;
            }
            if (w.compte >= max) {
                return false;
            }
            w.compte++;
            return true;
        }
    }

    public long retryAfterSeconds(String cle) {
        Window w = fenetres.get(cle);
        if (w == null) {
            return 0;
        }
        synchronized (w) {
            long restant = fenetreMs - (horloge.getAsLong() - w.debut);
            return Math.max(1, (restant + 999) / 1000);
        }
    }
}
