package com.unitech.praticien_service.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unitech.praticien_service.dto.CreneauRequest;
import com.unitech.praticien_service.dto.CreneauResponse;
import com.unitech.praticien_service.dto.PraticienCreateRequest;
import com.unitech.praticien_service.dto.PraticienRequest;
import com.unitech.praticien_service.dto.PraticienResponse;
import com.unitech.praticien_service.exception.ApiException;
import com.unitech.praticien_service.model.Creneau;
import com.unitech.praticien_service.model.Praticien;
import com.unitech.praticien_service.repository.CreneauRepository;
import com.unitech.praticien_service.repository.PraticienRepository;

@Service
public class PraticienService {

    private final PraticienRepository praticiens;
    private final CreneauRepository creneaux;
    private final PasswordEncoder passwordEncoder;

    public PraticienService(PraticienRepository praticiens, CreneauRepository creneaux,
            PasswordEncoder passwordEncoder) {
        this.praticiens = praticiens;
        this.creneaux = creneaux;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PraticienResponse creer(PraticienCreateRequest request) {
        String username = normaliserUsername(request.username());
        if (praticiens.existsByUsernameIgnoreCase(username)) {
            throw ApiException.conflict("Cet identifiant est déjà utilisé");
        }
        Praticien p = new Praticien();
        appliquer(p, new PraticienRequest(request.nom(), request.prenom(), request.specialite(), request.site()));
        p.setUsername(username);
        p.setPasswordHash(passwordEncoder.encode(request.password()));
        try {
            return PraticienResponse.from(praticiens.saveAndFlush(p));
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("Cet identifiant est déjà utilisé");
        }
    }

    @Transactional
    public PraticienResponse mettreAJour(Long id, PraticienRequest request) {
        Praticien p = trouver(id);
        appliquer(p, request);
        return PraticienResponse.from(praticiens.save(p));
    }

    @Transactional(readOnly = true)
    public PraticienResponse consulter(Long id) {
        return PraticienResponse.from(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<PraticienResponse> lister() {
        return praticiens.findAllByOrderByNomAscPrenomAsc().stream().map(PraticienResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AuthenticatedAccount authentifier(String username, String password) {
        if (username == null || password == null) {
            return AuthenticatedAccount.refuse();
        }
        Optional<Praticien> praticien = praticiens.findByUsernameIgnoreCase(normaliserUsername(username));
        if (praticien.isEmpty() || praticien.get().getPasswordHash() == null
                || !passwordEncoder.matches(password, praticien.get().getPasswordHash())) {
            return AuthenticatedAccount.refuse();
        }
        Praticien compte = praticien.get();
        return new AuthenticatedAccount(true, compte.getId(), compte.getUsername(), compte.getNom(), compte.getPrenom());
    }

    @Transactional
    public CreneauResponse ajouterCreneau(Long praticienId, CreneauRequest request) {
        Praticien p = trouver(praticienId);
        if (creneaux.existsByPraticienIdAndDateCreneauAndHeureCreneau(praticienId, request.date(), request.heure())) {
            throw ApiException.conflict("Ce praticien propose déjà un créneau à cette date et cette heure");
        }
        Creneau c = new Creneau();
        c.setPraticien(p);
        c.setDateCreneau(request.date());
        c.setHeureCreneau(request.heure());
        return CreneauResponse.from(creneaux.save(c));
    }

    @Transactional(readOnly = true)
    public List<CreneauResponse> creneauxDuPraticien(Long praticienId) {
        trouver(praticienId);
        return creneaux.findByPraticienIdOrderByDateCreneauAscHeureCreneauAsc(praticienId).stream()
                .map(CreneauResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CreneauResponse> tousLesCreneaux(Long praticienId) {
        if (praticienId != null) {
            return creneauxDuPraticien(praticienId);
        }
        return creneaux.findAllByOrderByDateCreneauAscHeureCreneauAsc().stream()
                .map(CreneauResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CreneauResponse consulterCreneau(Long id) {
        return creneaux.findById(id).map(CreneauResponse::from)
                .orElseThrow(() -> ApiException.notFound("Créneau introuvable : " + id));
    }

    private Praticien trouver(Long id) {
        return praticiens.findById(id)
                .orElseThrow(() -> ApiException.notFound("Praticien introuvable : " + id));
    }

    private void appliquer(Praticien p, PraticienRequest r) {
        p.setNom(r.nom());
        p.setPrenom(r.prenom());
        p.setSpecialite(r.specialite());
        p.setSite(r.site());
    }

    private String normaliserUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public record AuthenticatedAccount(boolean authenticated, Long id, String username, String nom, String prenom) {
        static AuthenticatedAccount refuse() {
            return new AuthenticatedAccount(false, null, null, null, null);
        }
    }
}
