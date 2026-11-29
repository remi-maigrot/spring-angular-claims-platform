import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { authGuard, roleGuard } from './auth.guards';
import { clearStoredSession, storeSession } from './session-storage';
import { session } from './testing';

describe('auth guards', () => {
  const route = {} as ActivatedRouteSnapshot;
  const state = { url: '/handler' } as RouterStateSnapshot;

  function setup(): Router {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
    return TestBed.inject(Router);
  }

  afterEach(() => clearStoredSession());

  it('redirects anonymous users to the login page and keeps the requested URL', () => {
    const router = setup();

    const result = TestBed.runInInjectionContext(() => authGuard(route, state)) as UrlTree;

    expect(router.serializeUrl(result)).toBe('/login?returnUrl=%2Fhandler');
  });

  it('lets a user reach a page reserved to their role', () => {
    storeSession(session('CLAIMS_HANDLER'));
    setup();

    const result = TestBed.runInInjectionContext(() => roleGuard('CLAIMS_HANDLER')(route, state));

    expect(result).toBeTrue();
  });

  it('sends a policyholder trying to open the admin area back to their own home page', () => {
    storeSession(session('POLICYHOLDER'));
    const router = setup();

    const result = TestBed.runInInjectionContext(() => roleGuard('ADMIN')(route, state)) as UrlTree;

    expect(router.serializeUrl(result)).toBe('/policyholder');
  });
});
