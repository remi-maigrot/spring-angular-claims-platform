import { Routes } from '@angular/router';

export const POLICYHOLDER_ROUTES: Routes = [
  {
    path: '',
    title: 'Mes dossiers',
    loadComponent: () =>
      import('./dashboard/policyholder-dashboard.component').then((m) => m.PolicyholderDashboardComponent),
  },
];
