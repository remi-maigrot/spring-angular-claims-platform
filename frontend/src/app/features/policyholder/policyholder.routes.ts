import { Routes } from '@angular/router';

export const POLICYHOLDER_ROUTES: Routes = [
  {
    path: '',
    title: 'Mes dossiers',
    loadComponent: () =>
      import('./dashboard/policyholder-dashboard.component').then((m) => m.PolicyholderDashboardComponent),
  },
  {
    path: 'claims/new',
    title: 'Déclarer un sinistre',
    loadComponent: () => import('./declare/declare-claim.component').then((m) => m.DeclareClaimComponent),
  },
  {
    path: 'claims/:id',
    title: 'Mon dossier',
    loadComponent: () =>
      import('./claim-detail/policyholder-claim-detail.component').then(
        (m) => m.PolicyholderClaimDetailComponent,
      ),
  },
];
