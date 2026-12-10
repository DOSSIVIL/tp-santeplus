package com.unitech.praticien_service.config;

import java.time.LocalDate;
import java.time.LocalTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.unitech.praticien_service.model.Creneau;
import com.unitech.praticien_service.model.Praticien;
import com.unitech.praticien_service.repository.CreneauRepository;
import com.unitech.praticien_service.repository.PraticienRepository;

/**
 * Jeu de données fictif : deux praticiens et trois créneaux (ids 1, 2, 3 sur une base vide).
 * Les dates sont calculées à partir de demain pour rester toujours dans le futur.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final PraticienRepository praticiens;
    private final CreneauRepository creneaux;

    public DataInitializer(PraticienRepository praticiens, CreneauRepository creneaux) {
        this.praticiens = praticiens;
        this.creneaux = creneaux;
    }

    @Override
    public void run(String... args) {
        if (praticiens.count() > 0) {
            return;
        }
        Praticien dubois = praticiens.save(praticien("Dubois", "Claire", "Médecine générale", "Site Paris Centre"));
        Praticien benali = praticiens.save(praticien("Benali", "Karim", "Cardiologie", "Site Lyon Nord"));

        LocalDate demain = LocalDate.now().plusDays(1);
        creneaux.save(creneau(dubois, demain, LocalTime.of(9, 0)));
        creneaux.save(creneau(dubois, demain, LocalTime.of(9, 30)));
        creneaux.save(creneau(benali, demain.plusDays(1), LocalTime.of(10, 0)));
        log.info("Jeu de données Praticiens chargé (2 praticiens, 3 créneaux fictifs)");
    }

    private Praticien praticien(String nom, String prenom, String specialite, String site) {
        Praticien p = new Praticien();
        p.setNom(nom);
        p.setPrenom(prenom);
        p.setSpecialite(specialite);
        p.setSite(site);
        return p;
    }

    private Creneau creneau(Praticien p, LocalDate date, LocalTime heure) {
        Creneau c = new Creneau();
        c.setPraticien(p);
        c.setDateCreneau(date);
        c.setHeureCreneau(heure);
        return c;
    }
}
