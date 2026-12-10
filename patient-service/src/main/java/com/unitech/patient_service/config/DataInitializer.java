package com.unitech.patient_service.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.unitech.patient_service.model.Patient;
import com.unitech.patient_service.model.StatutPatient;
import com.unitech.patient_service.repository.PatientRepository;

/** Jeu de données fictif : deux patients (ids 1 et 2 sur une base vide). */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PatientRepository repository;

    public DataInitializer(PatientRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(patient("Martin", "Alice", LocalDate.of(1990, 4, 12), "0600000001", "alice.martin@example.test"));
        repository.save(patient("Lefevre", "Bruno", LocalDate.of(1985, 9, 30), "0600000002", "bruno.lefevre@example.test"));
        log.info("Jeu de données Patients chargé (2 patients fictifs)");
    }

    private Patient patient(String nom, String prenom, LocalDate naissance, String tel, String email) {
        Patient p = new Patient();
        p.setNom(nom);
        p.setPrenom(prenom);
        p.setDateNaissance(naissance);
        p.setTelephone(tel);
        p.setEmail(email);
        p.setStatut(StatutPatient.ACTIF);
        return p;
    }
}
