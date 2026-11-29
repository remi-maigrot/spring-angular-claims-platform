import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';
import { clearStoredSession, storeSession } from './session-storage';
import { session } from './testing';

describe('authInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    storeSession(session('POLICYHOLDER'));
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => {
    controller.verify();
    clearStoredSession();
  });

  it('adds the bearer token to API calls', () => {
    http.get('/api/claims').subscribe();

    const request = controller.expectOne('/api/claims');
    expect(request.request.headers.get('Authorization')).toBe('Bearer header.payload.signature');
    request.flush({});
  });

  it('does not leak the token to other origins', () => {
    http.get('https://fonts.googleapis.com/css').subscribe();

    const request = controller.expectOne('https://fonts.googleapis.com/css');
    expect(request.request.headers.has('Authorization')).toBeFalse();
    request.flush('');
  });

  it('expires the session when the API answers 401', () => {
    const expire = spyOn(auth, 'expireSession');

    http.get('/api/claims').subscribe({ error: () => undefined });
    controller.expectOne('/api/claims').flush({ status: 401 }, { status: 401, statusText: 'Unauthorized' });

    expect(expire).toHaveBeenCalled();
  });

  it('lets the login form handle its own 401', () => {
    const expire = spyOn(auth, 'expireSession');

    http.post('/api/auth/login', {}).subscribe({ error: () => undefined });
    controller
      .expectOne('/api/auth/login')
      .flush({ status: 401 }, { status: 401, statusText: 'Unauthorized' });

    expect(expire).not.toHaveBeenCalled();
  });
});
