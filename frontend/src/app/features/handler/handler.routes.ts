import { Routes } from '@angular/router';

export const HANDLER_ROUTES: Routes = [
  {
    path: '',
    title: 'File des sinistres',
    loadComponent: () => import('./queue/claim-queue.component').then((m) => m.ClaimQueueComponent),
  },
  {
    path: 'claims/:id',
    title: 'Instruction du dossier',
    loadComponent: () =>
      import('./claim-detail/handler-claim-detail.component').then((m) => m.HandlerClaimDetailComponent),
  },
];
