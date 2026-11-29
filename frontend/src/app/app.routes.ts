import { Routes } from '@angular/router';
import { anonymousGuard, authGuard, homeRedirectGuard, roleGuard } from './core/auth/auth.guards';
import { ShellComponent } from './core/layout/shell.component';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Connexion',
    canActivate: [anonymousGuard],
    loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        pathMatch: 'full',
        canActivate: [homeRedirectGuard],
        children: [],
      },
      {
        path: 'policyholder',
        canActivate: [roleGuard('POLICYHOLDER')],
        loadChildren: () =>
          import('./features/policyholder/policyholder.routes').then((m) => m.POLICYHOLDER_ROUTES),
      },
      {
        path: 'handler',
        canActivate: [roleGuard('CLAIMS_HANDLER')],
        loadChildren: () => import('./features/handler/handler.routes').then((m) => m.HANDLER_ROUTES),
      },
      {
        path: 'admin',
        canActivate: [roleGuard('ADMIN')],
        loadChildren: () => import('./features/admin/admin.routes').then((m) => m.ADMIN_ROUTES),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
