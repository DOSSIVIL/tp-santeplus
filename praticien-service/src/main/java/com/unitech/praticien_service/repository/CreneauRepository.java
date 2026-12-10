package com.unitech.praticien_service.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitech.praticien_service.model.Creneau;

public interface CreneauRepository extends JpaRepository<Creneau, Long> {

    List<Creneau> findAllByOrderByDateCreneauAscHeureCreneauAsc();

    List<Creneau> findByPraticienIdOrderByDateCreneauAscHeureCreneauAsc(Long praticienId);

    boolean existsByPraticienIdAndDateCreneauAndHeureCreneau(Long praticienId, LocalDate date, LocalTime heure);
}
