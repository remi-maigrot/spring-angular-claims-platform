import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  {
    path: '',
    title: 'Tableau de bord',
    loadComponent: () =>
      import('./dashboard/admin-dashboard.component').then((m) => m.AdminDashboardComponent),
  },
  {
    path: 'users',
    title: 'Utilisateurs',
    loadComponent: () => import('./users/user-list.component').then((m) => m.UserListComponent),
  },
  {
    path: 'follow-up',
    title: 'Traitements de relance',
    loadComponent: () => import('./follow-up/follow-up.component').then((m) => m.FollowUpComponent),
  },
];
