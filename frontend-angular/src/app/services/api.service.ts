import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Dashboard,
  Disponibilite,
  Historique,
  NotificationLog,
  NouveauPatient,
  NouveauPraticien,
  Patient,
  Praticien,
  RendezVous,
  StatutPatient
} from '../models/models';

/** Toutes les requêtes passent par la passerelle API (jamais directement par un microservice). */
@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private gatewayUrl = 'http://localhost:8080';

  constructor(private readonly http: HttpClient) {}

  // --- Patients ---
  patients(): Observable<Patient[]> {
    return this.http.get<Patient[]>(`${this.gatewayUrl}/patients`);
  }

  creerPatient(patient: NouveauPatient): Observable<Patient> {
    return this.http.post<Patient>(`${this.gatewayUrl}/patients`, patient);
  }

  patient(id: number): Observable<Patient> {
    return this.http.get<Patient>(`${this.gatewayUrl}/patients/${id}`);
  }

  changerStatut(id: number, statut: StatutPatient): Observable<Patient> {
    return this.http.patch<Patient>(`${this.gatewayUrl}/patients/${id}/statut`, { statut });
  }

  // --- Praticiens et créneaux ---
  praticiens(): Observable<Praticien[]> {
    return this.http.get<Praticien[]>(`${this.gatewayUrl}/praticiens`);
  }

  creerPraticien(praticien: NouveauPraticien): Observable<Praticien> {
    return this.http.post<Praticien>(`${this.gatewayUrl}/praticiens`, praticien);
  }

  praticien(id: number): Observable<Praticien> {
    return this.http.get<Praticien>(`${this.gatewayUrl}/praticiens/${id}`);
  }

  creneauxDuPraticien(praticienId: number): Observable<unknown[]> {
    return this.http.get<unknown[]>(`${this.gatewayUrl}/praticiens/${praticienId}/creneaux`);
  }

  ajouterCreneau(praticienId: number, date: string, heure: string): Observable<unknown> {
    return this.http.post(`${this.gatewayUrl}/praticiens/${praticienId}/creneaux`, { date, heure });
  }

  disponibilites(praticienId?: number): Observable<Disponibilite[]> {
    let params = new HttpParams();
    if (praticienId) {
      params = params.set('praticienId', praticienId);
    }
    return this.http.get<Disponibilite[]>(`${this.gatewayUrl}/disponibilites`, { params });
  }

  // --- Rendez-vous ---
  reserver(patientId: number, creneauId: number): Observable<RendezVous> {
    return this.http.post<RendezVous>(`${this.gatewayUrl}/rendez-vous`, { patientId, creneauId });
  }

  annuler(rendezVousId: number): Observable<RendezVous> {
    return this.http.post<RendezVous>(`${this.gatewayUrl}/rendez-vous/${rendezVousId}/annulation`, {});
  }

  rendezVous(statut?: string): Observable<RendezVous[]> {
    let params = new HttpParams();
    if (statut) {
      params = params.set('statut', statut);
    }
    return this.http.get<RendezVous[]>(`${this.gatewayUrl}/rendez-vous`, { params });
  }

  rendezVousPraticien(praticienId: number): Observable<RendezVous[]> {
    return this.http.get<RendezVous[]>(`${this.gatewayUrl}/rendez-vous/praticien/${praticienId}`);
  }

  // --- Service composite ---
  dashboard(patientId: number): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${this.gatewayUrl}/dashboard/${patientId}`);
  }

  historique(patientId: number, du: string, au: string, statut: string): Observable<Historique> {
    let params = new HttpParams();
    if (du) {
      params = params.set('du', du);
    }
    if (au) {
      params = params.set('au', au);
    }
    if (statut) {
      params = params.set('statut', statut);
    }
    return this.http.get<Historique>(`${this.gatewayUrl}/dashboard/${patientId}/historique`, { params });
  }

  // --- Notifications (secrétariat) ---
  notifications(): Observable<NotificationLog[]> {
    return this.http.get<NotificationLog[]>(`${this.gatewayUrl}/notifications`);
  }
}

/** Message lisible à partir d'une erreur HTTP renvoyée par la passerelle ou un service. */
export function messageErreur(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Passerelle injoignable (http://localhost:8080). Vérifiez que les services sont démarrés.';
    }
    const corps = err.error as { message?: string } | null;
    if (corps && typeof corps === 'object' && corps.message) {
      return `${corps.message} (HTTP ${err.status})`;
    }
    return `Erreur HTTP ${err.status}`;
  }
  return 'Erreur inattendue';
}
