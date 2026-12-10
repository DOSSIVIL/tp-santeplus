package com.unitech.rdv_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.unitech.rdv_service.model.RendezVous;

public interface RendezVousRepository extends JpaRepository<RendezVous, Long>, JpaSpecificationExecutor<RendezVous> {

    boolean existsByCreneauActifId(Long creneauId);

    /** Identifiants des créneaux ayant actuellement un rendez-vous confirmé. */
    @Query("select r.creneauActifId from RendezVous r where r.creneauActifId is not null")
    List<Long> findCreneauxOccupes();
}
