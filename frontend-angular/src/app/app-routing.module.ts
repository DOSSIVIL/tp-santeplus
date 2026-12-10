import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { connectedGuard, roleGuard } from './guards/role.guard';
import { LoginComponent } from './login/login.component';
import { PatientSpaceComponent } from './patient-space/patient-space.component';
import { ProfileComponent } from './profile/profile.component';
import { ProfessionalSpaceComponent } from './professional-space/professional-space.component';
import { SecretariatComponent } from './secretariat/secretariat.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'secretariat', component: SecretariatComponent, canActivate: [roleGuard('SECRETARIAT')] },
  { path: 'patient', component: PatientSpaceComponent, canActivate: [roleGuard('PATIENT')] },
  { path: 'praticien', component: ProfessionalSpaceComponent, canActivate: [roleGuard('PRATICIEN')] },
  { path: 'profil', component: ProfileComponent, canActivate: [connectedGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
