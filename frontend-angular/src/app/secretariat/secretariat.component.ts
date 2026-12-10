import { Component, OnInit } from '@angular/core';

import {
  Disponibilite,
  NotificationLog,
  NouveauPatient,
  NouveauPraticien,
  Patient,
  Praticien,
  RendezVous
} from '../models/models';
import { ApiService, messageErreur } from '../services/api.service';

type Onglet = 'rendezvous' | 'patients' | 'praticiens' | 'notifications';

@Component({
  selector: 'app-secretariat',
  templateUrl: './secretariat.component.html'
})
export class SecretariatComponent implements OnInit {
  onglet: Onglet = 'rendezvous';

  patients: Patient[] = [];
  praticiens: Praticien[] = [];
  disponibilites: Disponibilite[] = [];
  rendezVous: RendezVous[] = [];
  notifications: NotificationLog[] = [];

  message = '';
  erreur = '';

  nouveauPatient: NouveauPatient = {
    nom: '', prenom: '', dateNaissance: '', telephone: '', email: '', username: '', password: ''
  };
  nouveauPraticien: NouveauPraticien = {
    nom: '', prenom: '', specialite: '', site: '', username: '', password: ''
  };
  reservation: { patientId: number | null; creneauId: number | null } = { patientId: null, creneauId: null };
  filtreStatut = '';
  nouveauCreneau: { praticienId: number | null; date: string; heure: string } = {
    praticienId: null,
    date: '',
    heure: ''
  };

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.chargerTout();
  }

  choisir(onglet: Onglet): void {
    this.onglet = onglet;
    this.message = '';
    this.erreur = '';
    this.chargerTout();
  }

  get creneauxLibres(): Disponibilite[] {
    return this.disponibilites.filter(d => d.disponible);
  }

  private succes(texte: string): void {
    this.message = texte;
    this.erreur = '';
  }

  private echec(err: unknown): void {
    this.erreur = messageErreur(err);
    this.message = '';
  }

  chargerTout(): void {
    this.api.patients().subscribe({ next: p => (this.patients = p), error: e => this.echec(e) });
    this.api.praticiens().subscribe({ next: p => (this.praticiens = p), error: e => this.echec(e) });
    this.chargerDisponibilites();
    this.chargerRendezVous();
    if (this.onglet === 'notifications') {
      this.chargerNotifications();
    }
  }

  chargerDisponibilites(): void {
    this.api.disponibilites().subscribe({ next: d => (this.disponibilites = d), error: e => this.echec(e) });
  }

  chargerRendezVous(): void {
    this.api.rendezVous(this.filtreStatut).subscribe({ next: r => (this.rendezVous = r), error: e => this.echec(e) });
  }

  chargerNotifications(): void {
    this.api.notifications().subscribe({ next: n => (this.notifications = n), error: e => this.echec(e) });
  }

  // --- Patients ---
  creerPatient(): void {
    this.api.creerPatient(this.nouveauPatient).subscribe({
      next: p => {
        this.succes(`Patient ${p.prenom} ${p.nom} créé (id ${p.id})`);
        this.nouveauPatient = {
          nom: '', prenom: '', dateNaissance: '', telephone: '', email: '', username: '', password: ''
        };
        this.chargerTout();
      },
      error: e => this.echec(e)
    });
  }

  creerPraticien(): void {
    this.api.creerPraticien(this.nouveauPraticien).subscribe({
      next: p => {
        this.succes(`Praticien ${p.prenom} ${p.nom} créé (id ${p.id}, identifiant ${p.username})`);
        this.nouveauPraticien = { nom: '', prenom: '', specialite: '', site: '', username: '', password: '' };
        this.chargerTout();
      },
      error: e => this.echec(e)
    });
  }

  basculerStatut(p: Patient): void {
    const cible = p.statut === 'ACTIF' ? 'INACTIF' : 'ACTIF';
    this.api.changerStatut(p.id, cible).subscribe({
      next: () => {
        this.succes(`Patient ${p.prenom} ${p.nom} : statut ${cible}`);
        this.chargerTout();
      },
      error: e => this.echec(e)
    });
  }

  // --- Rendez-vous ---
  reserver(): void {
    const { patientId, creneauId } = this.reservation;
    if (patientId === null || creneauId === null) {
      return;
    }
    this.api.reserver(patientId, creneauId).subscribe({
      next: r => {
        this.succes(`Rendez-vous n°${r.id} confirmé : ${r.date} à ${r.heure.slice(0, 5)} avec ${r.praticienNom}`);
        this.reservation.creneauId = null;
        this.chargerTout();
      },
      error: e => {
        this.echec(e);
        this.chargerDisponibilites();
      }
    });
  }

  annuler(r: RendezVous): void {
    this.api.annuler(r.id).subscribe({
      next: () => {
        this.succes(`Rendez-vous n°${r.id} annulé : le créneau est de nouveau disponible`);
        this.chargerTout();
      },
      error: e => this.echec(e)
    });
  }

  // --- Créneaux ---
  ajouterCreneau(): void {
    const { praticienId, date, heure } = this.nouveauCreneau;
    if (praticienId === null || !date || !heure) {
      return;
    }
    this.api.ajouterCreneau(praticienId, date, heure).subscribe({
      next: () => {
        this.succes('Créneau ajouté');
        this.nouveauCreneau.date = '';
        this.nouveauCreneau.heure = '';
        this.chargerDisponibilites();
      },
      error: e => this.echec(e)
    });
  }

  creneauxDe(praticienId: number): Disponibilite[] {
    return this.disponibilites.filter(d => d.praticienId === praticienId);
  }
}
