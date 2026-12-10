import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { LoginResponse, Role } from '../models/models';

const CLE_SESSION = 'santeplus.session';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private gatewayUrl = 'http://localhost:8080';
  private courante: LoginResponse | null = this.lireSession();

  constructor(private readonly http: HttpClient) {}

  login(username: string, password: string, role: Role): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.gatewayUrl}/auth/login`, { username, password, role })
      .pipe(tap(session => this.enregistrer(session)));
  }

  logout(): void {
    this.courante = null;
    try {
      sessionStorage.removeItem(CLE_SESSION);
    } catch {
      /* stockage indisponible : on ignore */
    }
  }

  get session(): LoginResponse | null {
    return this.courante;
  }

  get token(): string | null {
    return this.courante ? this.courante.token : null;
  }

  estConnecte(role?: string): boolean {
    if (!this.courante) {
      return false;
    }
    return role ? this.courante.role === role : true;
  }

  private enregistrer(session: LoginResponse): void {
    this.courante = session;
    try {
      sessionStorage.setItem(CLE_SESSION, JSON.stringify(session));
    } catch {
      /* stockage indisponible : la session reste en mémoire */
    }
  }

  private lireSession(): LoginResponse | null {
    try {
      const brut = sessionStorage.getItem(CLE_SESSION);
      return brut ? (JSON.parse(brut) as LoginResponse) : null;
    } catch {
      return null;
    }
  }
}
