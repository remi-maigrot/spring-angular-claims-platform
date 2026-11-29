import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { homePathFor, Role } from './auth.models';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.isAuthenticated()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login'], {
    queryParams: { returnUrl: state.url },
  });
};

export const anonymousGuard: CanActivateFn = () => {
  const role = inject(AuthService).role();
  return role ? inject(Router).createUrlTree([homePathFor(role)]) : true;
};

export const homeRedirectGuard: CanActivateFn = () => {
  const role = inject(AuthService).role();
  return inject(Router).createUrlTree([role ? homePathFor(role) : '/login']);
};

/** Client-side convenience only: the API enforces the same rules on every request. */
export function roleGuard(...allowed: Role[]): CanActivateFn {
  return () => {
    const role = inject(AuthService).role();
    const router = inject(Router);
    if (!role) {
      return router.createUrlTree(['/login']);
    }
    return allowed.includes(role) ? true : router.createUrlTree([homePathFor(role)]);
  };
}
