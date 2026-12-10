package com.unitech.patient_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitech.patient_service.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findAllByOrderByNomAscPrenomAsc();

    Optional<Patient> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
