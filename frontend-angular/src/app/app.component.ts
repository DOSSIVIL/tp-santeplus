import { Component } from '@angular/core';
import { Router } from '@angular/router';

import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html'
})
export class AppComponent {
  constructor(readonly auth: AuthService, private readonly router: Router) {}

  deconnexion(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
