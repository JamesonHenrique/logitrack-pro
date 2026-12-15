import { Routes } from '@angular/router';
import { AppShellComponent } from './app-shell';
import { authGuard } from './auth.guard';
import { DashboardPage } from './dashboard.page';
import { LoginPage } from './login.page';
import { TripsPage } from './trips.page';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  {
    path: '',
    component: AppShellComponent,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardPage },
      { path: 'trips', component: TripsPage },
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
