import { Component } from '@angular/core';
import { Router } from '@angular/router';

import { messageErreur } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Role } from '../models/models';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html'
})
export class LoginComponent {
  username = '';
  password = '';
  role: Role = 'PATIENT';
  erreur = '';
  chargement = false;

  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  remplir(username: string, password: string, role: Role): void {
    this.username = username;
    this.password = password;
    this.role = role;
  }

  connecter(): void {
    this.erreur = '';
    this.chargement = true;
    this.auth.login(this.username, this.password, this.role).subscribe({
      next: session => {
        this.chargement = false;
        const espace = session.role === 'SECRETARIAT' ? '/secretariat'
          : session.role === 'PRATICIEN' ? '/praticien' : '/patient';
        this.router.navigate([espace]);
      },
      error: err => {
        this.chargement = false;
        this.erreur = messageErreur(err);
      }
    });
  }
}
