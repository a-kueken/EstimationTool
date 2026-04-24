import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'invite/:token',
    loadComponent: () =>
      import('./features/invite/invite.component').then((m) => m.InviteComponent),
  },
  {
    path: 'projekte',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/projekte/projekte.component').then((m) => m.ProjekteComponent),
  },
  {
    path: 'projekte/:projektId/schaetzanforderungen',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/schaetzanforderungen/schaetzanforderungen.component').then(
        (m) => m.SchaetzanforderungenComponent,
      ),
  },
  {
    path: 'schaetzanforderungen/:id/schaetzer-ansicht',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/schaetzanforderungen/schaetzer-ansicht.component').then(
        (m) => m.SchaetzerAnsichtComponent,
      ),
  },
  {
    path: 'schaetzanforderungen/:id/konsolidierung',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/schaetzanforderungen/konsolidierung.component').then(
        (m) => m.KonsolidierungComponent,
      ),
  },
  {
    path: 'schaetzanforderungen/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/schaetzanforderungen/schaetzanforderung-detail.component').then(
        (m) => m.SchaetzanforderungDetailComponent,
      ),
  },
  {
    path: '',
    redirectTo: 'projekte',
    pathMatch: 'full',
  },
];
