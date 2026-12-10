import { Component, OnInit } from '@angular/core';

import { Disponibilite, Praticien, RendezVous } from '../models/models';
import { ApiService, messageErreur } from '../services/api.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-professional-space',
  templateUrl: './professional-space.component.html'
})
export class ProfessionalSpaceComponent implements OnInit {
  praticienId = 0;
  profil: Praticien | null = null;
  rendezVous: RendezVous[] = [];
  disponibilites: Disponibilite[] = [];
  nouveauCreneau = { date: '', heure: '' };
  message = '';
  erreur = '';

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  ngOnInit(): void {
    this.praticienId = this.auth.session?.praticienId ?? 0;
    if (!this.praticienId) {
      this.erreur = 'Le compte connecté ne possède pas de profil praticien.';
      return;
    }
    this.charger();
  }

  charger(): void {
    this.api.praticien(this.praticienId).subscribe({
      next: profil => (this.profil = profil),
      error: err => this.echec(err)
    });
    this.api.rendezVousPraticien(this.praticienId).subscribe({
      next: rendezVous => (this.rendezVous = rendezVous),
      error: err => this.echec(err)
    });
    this.api.disponibilites(this.praticienId).subscribe({
      next: disponibilites => (this.disponibilites = disponibilites),
      error: err => this.echec(err)
    });
  }

  ajouterCreneau(): void {
    const { date, heure } = this.nouveauCreneau;
    if (!date || !heure) {
      return;
    }
    this.api.ajouterCreneau(this.praticienId, date, heure).subscribe({
      next: () => {
        this.message = 'Votre disponibilité a été ajoutée.';
        this.erreur = '';
        this.nouveauCreneau = { date: '', heure: '' };
        this.charger();
      },
      error: err => this.echec(err)
    });
  }

  private echec(err: unknown): void {
    this.erreur = messageErreur(err);
    this.message = '';
  }
}
