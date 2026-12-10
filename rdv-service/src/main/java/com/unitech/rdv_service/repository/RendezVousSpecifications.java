package com.unitech.rdv_service.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.unitech.rdv_service.model.RendezVous;
import com.unitech.rdv_service.model.StatutRendezVous;

import jakarta.persistence.criteria.Predicate;

/** Filtres optionnels (patient, statut, période sur la date du rendez-vous). */
public final class RendezVousSpecifications {

    private RendezVousSpecifications() {
    }

    public static Specification<RendezVous> filtre(Long patientId, StatutRendezVous statut, LocalDate du, LocalDate au) {
        return filtre(patientId, null, statut, du, au);
    }

    public static Specification<RendezVous> filtre(Long patientId, Long praticienId,
            StatutRendezVous statut, LocalDate du, LocalDate au) {
        return (root, query, cb) -> {
            List<Predicate> predicats = new ArrayList<>();
            if (patientId != null) {
                predicats.add(cb.equal(root.get("patientId"), patientId));
            }
            if (praticienId != null) {
                predicats.add(cb.equal(root.get("praticienId"), praticienId));
            }
            if (statut != null) {
                predicats.add(cb.equal(root.get("statut"), statut));
            }
            if (du != null) {
                predicats.add(cb.greaterThanOrEqualTo(root.<LocalDate>get("dateRdv"), du));
            }
            if (au != null) {
                predicats.add(cb.lessThanOrEqualTo(root.<LocalDate>get("dateRdv"), au));
            }
            return cb.and(predicats.toArray(new Predicate[0]));
        };
    }
}
