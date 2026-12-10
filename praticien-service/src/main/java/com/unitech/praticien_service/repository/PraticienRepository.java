package com.unitech.praticien_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitech.praticien_service.model.Praticien;

public interface PraticienRepository extends JpaRepository<Praticien, Long> {

    List<Praticien> findAllByOrderByNomAscPrenomAsc();

    Optional<Praticien> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
