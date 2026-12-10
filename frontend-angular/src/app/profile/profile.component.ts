import { Component, OnInit } from '@angular/core';

import { Patient, Praticien } from '../models/models';
import { ApiService, messageErreur } from '../services/api.service';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html'
})
export class ProfileComponent implements OnInit {
  patient: Patient | null = null;
  praticien: Praticien | null = null;
  erreur = '';
  chargement = true;

  constructor(readonly auth: AuthService, private readonly api: ApiService) {}

  ngOnInit(): void {
    const session = this.auth.session;
    if (!session) {
      this.chargement = false;
      return;
    }

    if (session.role === 'PATIENT' && session.patientId !== null) {
      this.api.patient(session.patientId).subscribe({
        next: patient => {
          this.patient = patient;
          this.chargement = false;
        },
        error: err => this.echec(err)
      });
    } else if (session.role === 'PRATICIEN' && session.praticienId !== null) {
      this.api.praticien(session.praticienId).subscribe({
        next: praticien => {
          this.praticien = praticien;
          this.chargement = false;
        },
        error: err => this.echec(err)
      });
    } else {
      this.chargement = false;
    }
  }

  private echec(err: unknown): void {
    this.erreur = messageErreur(err);
    this.chargement = false;
  }
}
