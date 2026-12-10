package com.unitech.composite_service.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.unitech.composite_service.client.CreneauInfo;
import com.unitech.composite_service.client.PatientClient;
import com.unitech.composite_service.client.PatientInfo;
import com.unitech.composite_service.client.PraticienClient;
import com.unitech.composite_service.client.PraticienInfo;
import com.unitech.composite_service.client.RdvClient;
import com.unitech.composite_service.client.RdvInfo;
import com.unitech.composite_service.dto.DashboardResponse;
import com.unitech.composite_service.dto.DisponibiliteResponse;
import com.unitech.composite_service.dto.HistoriqueResponse;
import com.unitech.composite_service.dto.RendezVousDetail;
import com.unitech.composite_service.exception.ApiException;

/**
 * Service composite : agrège Patients, Praticiens et Rendez-vous par REST.
 * Patients et Rendez-vous sont indispensables (erreur 503 si l'un est en panne) ;
 * Praticiens est facultatif pour le tableau de bord : en cas de panne on répond quand même,
 * avec un avertissement et sans les détails des praticiens (dégradation gracieuse).
 */
@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final PatientClient patientClient;
    private final PraticienClient praticienClient;
    private final RdvClient rdvClient;

    public DashboardService(PatientClient patientClient, PraticienClient praticienClient, RdvClient rdvClient) {
        this.patientClient = patientClient;
        this.praticienClient = praticienClient;
        this.rdvClient = rdvClient;
    }

    public DashboardResponse tableauDeBord(Long patientId) {
        PatientInfo patient = patientClient.trouver(patientId)
                .orElseThrow(() -> ApiException.notFound("Patient introuvable : " + patientId));

        List<RdvInfo> prochains = rdvClient.lister(patientId, "CONFIRME", LocalDate.now(), null).stream()
                .sorted(Comparator.comparing(RdvInfo::date).thenComparing(RdvInfo::heure))
                .toList();

        List<String> avertissements = new ArrayList<>();
        Map<Long, PraticienInfo> praticiens = chargerPraticiens(prochains, avertissements);

        List<RendezVousDetail> details = prochains.stream()
                .map(r -> new RendezVousDetail(r, praticiens.get(r.praticienId())))
                .toList();

        return new DashboardResponse(patient, details, new ArrayList<>(praticiens.values()), avertissements,
                Instant.now());
    }

    public HistoriqueResponse historique(Long patientId, LocalDate du, LocalDate au, String statut) {
        String statutNormalise = normaliserStatut(statut);
        if (du != null && au != null && au.isBefore(du)) {
            throw ApiException.badRequest("La date de fin doit être postérieure à la date de début");
        }
        patientClient.trouver(patientId)
                .orElseThrow(() -> ApiException.notFound("Patient introuvable : " + patientId));

        List<RdvInfo> rdvs = rdvClient.lister(patientId, statutNormalise, du, au);
        List<String> avertissements = new ArrayList<>();
        Map<Long, PraticienInfo> praticiens = chargerPraticiens(rdvs, avertissements);

        List<RendezVousDetail> details = rdvs.stream()
                .map(r -> new RendezVousDetail(r, praticiens.get(r.praticienId())))
                .toList();
        return new HistoriqueResponse(patientId, du, au, statutNormalise, details.size(), details, avertissements);
    }

    public List<DisponibiliteResponse> disponibilites(Long praticienId) {
        List<CreneauInfo> creneaux = praticienClient.creneaux(praticienId);
        Set<Long> occupes = new HashSet<>(rdvClient.creneauxOccupes());
        return creneaux.stream()
                .map(c -> new DisponibiliteResponse(c.id(), c.date(), c.heure(), c.praticienId(), c.praticien(),
                        !occupes.contains(c.id())))
                .toList();
    }

    private Map<Long, PraticienInfo> chargerPraticiens(List<RdvInfo> rdvs, List<String> avertissements) {
        Map<Long, PraticienInfo> resultat = new LinkedHashMap<>();
        boolean avertissementEmis = false;
        for (RdvInfo r : rdvs) {
            Long id = r.praticienId();
            if (id == null || resultat.containsKey(id)) {
                continue;
            }
            try {
                praticienClient.trouver(id).ifPresent(p -> resultat.put(id, p));
            } catch (ApiException e) {
                log.warn("Praticien {} non chargé : {}", id, e.getMessage());
                if (!avertissementEmis) {
                    avertissements.add("Service Praticiens indisponible : informations des praticiens non chargées");
                    avertissementEmis = true;
                }
            }
        }
        return resultat;
    }

    private String normaliserStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return null;
        }
        String s = statut.trim().toUpperCase();
        if (!s.equals("CONFIRME") && !s.equals("ANNULE")) {
            throw ApiException.badRequest("Statut invalide : " + statut + " (valeurs : CONFIRME, ANNULE)");
        }
        return s;
    }
}
