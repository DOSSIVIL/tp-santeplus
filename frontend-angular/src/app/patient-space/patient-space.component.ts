import { Component, OnInit } from '@angular/core';

import { Dashboard, Disponibilite, Historique, RendezVousDetail } from '../models/models';
import { ApiService, messageErreur } from '../services/api.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-patient-space',
  templateUrl: './patient-space.component.html'
})
export class PatientSpaceComponent implements OnInit {
  patientId = 0;

  dashboard: Dashboard | null = null;
  disponibilites: Disponibilite[] = [];
  historique: Historique | null = null;

  creneauChoisi: number | null = null;
  filtre = { du: '', au: '', statut: '' };

  message = '';
  erreur = '';

  constructor(private readonly api: ApiService, private readonly auth: AuthService) {}

  ngOnInit(): void {
    this.patientId = this.auth.session?.patientId ?? 0;
    this.charger();
  }

  get creneauxLibres(): Disponibilite[] {
    return this.disponibilites.filter(d => d.disponible);
  }

  private echec(err: unknown): void {
    this.erreur = messageErreur(err);
    this.message = '';
  }

  charger(): void {
    this.api.dashboard(this.patientId).subscribe({
      next: d => (this.dashboard = d),
      error: e => this.echec(e)
    });
    this.api.disponibilites().subscribe({
      next: d => (this.disponibilites = d),
      error: e => this.echec(e)
    });
  }

  reserver(): void {
    if (this.creneauChoisi === null) {
      return;
    }
    this.api.reserver(this.patientId, this.creneauChoisi).subscribe({
      next: r => {
        this.message = `Rendez-vous confirmé le ${r.date} à ${r.heure.slice(0, 5)} avec ${r.praticienNom}`;
        this.erreur = '';
        this.creneauChoisi = null;
        this.charger();
      },
      error: e => {
        this.echec(e);
        this.charger();
      }
    });
  }

  annuler(detail: RendezVousDetail): void {
    this.api.annuler(detail.rendezVous.id).subscribe({
      next: () => {
        this.message = `Rendez-vous n°${detail.rendezVous.id} annulé`;
        this.erreur = '';
        this.charger();
        if (this.historique) {
          this.chargerHistorique();
        }
      },
      error: e => this.echec(e)
    });
  }

  chargerHistorique(): void {
    this.api.historique(this.patientId, this.filtre.du, this.filtre.au, this.filtre.statut).subscribe({
      next: h => {
        this.historique = h;
        this.erreur = '';
      },
      error: e => this.echec(e)
    });
  }
}
