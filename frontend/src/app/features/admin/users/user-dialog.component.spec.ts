import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { of, throwError } from 'rxjs';
import { UserProfile } from '../../../core/auth/auth.models';
import { userProfile } from '../../../core/auth/testing';
import { AdminService } from '../data/admin.service';
import { PASSWORD_PATTERN, UserDialogComponent } from './user-dialog.component';

describe('UserDialogComponent', () => {
  let fixture: ComponentFixture<UserDialogComponent>;
  let admin: jasmine.SpyObj<AdminService>;
  let dialogRef: jasmine.SpyObj<MatDialogRef<UserDialogComponent>>;

  function render(user: UserProfile | null): void {
    admin = jasmine.createSpyObj<AdminService>('AdminService', ['createUser', 'updateUser']);
    dialogRef = jasmine.createSpyObj('MatDialogRef', ['close']);
    TestBed.configureTestingModule({
      imports: [UserDialogComponent],
      providers: [
        provideNoopAnimations(),
        { provide: AdminService, useValue: admin },
        { provide: MatDialogRef, useValue: dialogRef },
        { provide: MAT_DIALOG_DATA, useValue: user },
      ],
    });
    fixture = TestBed.createComponent(UserDialogComponent);
    fixture.detectChanges();
  }

  function type(testId: string, value: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`[data-testid="${testId}"]`);
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function save(): void {
    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('[data-testid="user-save"]')!
      .click();
    fixture.detectChanges();
  }

  it('requires a password with letters and digits of at least 12 characters', () => {
    expect(PASSWORD_PATTERN.test('Bienvenue-2026')).toBeTrue();
    expect(PASSWORD_PATTERN.test('motdepasse12')).toBeTrue();
    expect(PASSWORD_PATTERN.test('motdepassesecret')).toBeFalse();
    expect(PASSWORD_PATTERN.test('Court-1')).toBeFalse();
  });

  it('creates the account and closes with the saved user', () => {
    render(null);
    const created = userProfile('CLAIMS_HANDLER', { email: 'lucie.martin@horizon-assurances.example' });
    admin.createUser.and.returnValue(of(created));
    type('user-email', 'lucie.martin@horizon-assurances.example');
    type('user-first-name', 'Lucie');
    type('user-last-name', 'Martin');
    type('user-password', 'Bienvenue-2026');

    save();

    expect(admin.createUser).toHaveBeenCalledWith(
      jasmine.objectContaining({ email: 'lucie.martin@horizon-assurances.example', role: 'CLAIMS_HANDLER' }),
    );
    expect(dialogRef.close).toHaveBeenCalledWith(created);
  });

  it('keeps the dialog open and shows the server message on conflict', () => {
    render(userProfile('ADMIN'));
    admin.updateUser.and.returnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 422,
            error: {
              status: 422,
              code: 'SELF_LOCKOUT',
              detail: 'Vous ne pouvez pas désactiver votre propre compte.',
            },
          }),
      ),
    );

    save();

    expect(dialogRef.close).not.toHaveBeenCalled();
    expect((fixture.nativeElement as HTMLElement).querySelector('[role="alert"]')?.textContent).toContain(
      'votre propre compte',
    );
  });
});
