export type Role = 'SECRETARIAT' | 'PATIENT' | 'PRATICIEN';
export type StatutPatient = 'ACTIF' | 'INACTIF';
export type StatutRdv = 'CONFIRME' | 'ANNULE';

export interface LoginResponse {
  token: string;
  username: string;
  role: Role;
  patientId: number | null;
  praticienId: number | null;
  expiresAt: string;
}

export interface Patient {
  id: number;
  nom: string;
  prenom: string;
  dateNaissance: string;
  telephone: string;
  email: string;
  username: string | null;
  statut: StatutPatient;
}

export interface NouveauPatient {
  nom: string;
  prenom: string;
  dateNaissance: string;
  telephone: string;
  email: string;
  username: string;
  password: string;
}

export interface Praticien {
  id: number;
  nom: string;
  prenom: string;
  specialite: string;
  site: string;
  username: string | null;
}

export interface NouveauPraticien {
  nom: string;
  prenom: string;
  specialite: string;
  site: string;
  username: string;
  password: string;
}

export interface Disponibilite {
  creneauId: number;
  date: string;
  heure: string;
  praticienId: number;
  praticien: Praticien | null;
  disponible: boolean;
}

export interface RendezVous {
  id: number;
  patientId: number;
  patientNom: string;
  patientPrenom: string;
  creneauId: number;
  praticienId: number;
  praticienNom: string;
  date: string;
  heure: string;
  statut: StatutRdv;
  dateCreation: string;
  dateAnnulation: string | null;
}

export interface RendezVousDetail {
  rendezVous: RendezVous;
  praticien: Praticien | null;
}

export interface Dashboard {
  patient: Patient;
  prochainsRendezVous: RendezVousDetail[];
  praticiens: Praticien[];
  avertissements: string[];
  genereLe: string;
}

export interface Historique {
  patientId: number;
  du: string | null;
  au: string | null;
  statut: string | null;
  total: number;
  rendezVous: RendezVousDetail[];
  avertissements: string[];
}

export interface NotificationLog {
  id: number;
  eventId: string;
  type: string;
  rendezVousId: number;
  patientId: number;
  destinataire: string;
  objet: string;
  statutCourriel: string;
  statutPush: string;
  detailPush: string | null;
  creeLe: string;
}
