import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { userProfile } from '../../../core/auth/testing';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let auth: jasmine.SpyObj<AuthService>;
  let router: Router;

  beforeEach(() => {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['login']);
    TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([]), provideNoopAnimations(), { provide: AuthService, useValue: auth }],
    });
    fixture = TestBed.createComponent(LoginComponent);
    router = TestBed.inject(Router);
    fixture.detectChanges();
  });

  function fillAndSubmit(email: string, password: string): void {
    const element: HTMLElement = fixture.nativeElement;
    const emailInput = element.querySelector<HTMLInputElement>('input[type="email"]')!;
    const passwordInput = element.querySelector<HTMLInputElement>('input[autocomplete="current-password"]')!;
    emailInput.value = email;
    emailInput.dispatchEvent(new Event('input'));
    passwordInput.value = password;
    passwordInput.dispatchEvent(new Event('input'));
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    fixture.detectChanges();
  }

  it('does not call the API while the form is invalid', () => {
    fillAndSubmit('not-an-email', '');

    expect(auth.login).not.toHaveBeenCalled();
  });

  it('navigates to the home page of the user role after login', () => {
    auth.login.and.returnValue(of(userProfile('CLAIMS_HANDLER')));
    const navigate = spyOn(router, 'navigateByUrl').and.resolveTo(true);

    fillAndSubmit('julien.mercier@horizon-assurances.example', 'Demo2026!');

    expect(navigate).toHaveBeenCalledWith('/handler');
  });

  it('shows the server message when credentials are rejected', () => {
    auth.login.and.returnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 401,
            error: { status: 401, detail: 'Email ou mot de passe incorrect.' },
          }),
      ),
    );

    fillAndSubmit('claire.dubois@example.com', 'wrong');

    const alert: HTMLElement = fixture.nativeElement.querySelector('[role="alert"]');
    expect(alert.textContent).toContain('Email ou mot de passe incorrect.');
  });
});
