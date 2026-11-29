import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { LoginResponse } from './auth.models';
import { AuthService } from './auth.service';
import { clearStoredSession, readStoredSession, storeSession } from './session-storage';
import { session, userProfile } from './testing';

describe('AuthService', () => {
  let http: HttpTestingController;

  function createService(): AuthService {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  beforeEach(() => clearStoredSession());
  afterEach(() => clearStoredSession());

  it('stores the session and exposes the user after a successful login', () => {
    const service = createService();
    const response: LoginResponse = {
      accessToken: 'token',
      tokenType: 'Bearer',
      expiresAt: new Date(Date.now() + 60_000).toISOString(),
      user: userProfile('CLAIMS_HANDLER'),
    };

    service.login('julien.mercier@horizon-assurances.example', 'secret').subscribe();
    http.expectOne('/api/auth/login').flush(response);

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.role()).toBe('CLAIMS_HANDLER');
    expect(service.accessToken()).toBe('token');
    expect(readStoredSession()?.accessToken).toBe('token');
  });

  it('restores a valid session from storage', () => {
    storeSession(session('ADMIN'));

    const service = createService();

    expect(service.role()).toBe('ADMIN');
  });

  it('ignores an expired stored session', () => {
    storeSession(session('ADMIN', -1000));

    const service = createService();

    expect(service.isAuthenticated()).toBeFalse();
  });

  it('clears the session and returns to the login page on logout', () => {
    storeSession(session('POLICYHOLDER'));
    const service = createService();
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);

    service.logout();

    expect(service.isAuthenticated()).toBeFalse();
    expect(readStoredSession()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
