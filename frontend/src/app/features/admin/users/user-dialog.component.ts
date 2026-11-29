import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { Observable } from 'rxjs';
import { Role, ROLE_LABELS, UserProfile } from '../../../core/auth/auth.models';
import { problemMessage } from '../../../core/http/problem-detail';
import { AdminService } from '../data/admin.service';

export const PASSWORD_PATTERN = /^(?=.*[A-Za-z])(?=.*\d).{12,128}$/;

@Component({
  selector: 'app-user-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatSlideToggleModule,
  ],
  templateUrl: './user-dialog.component.html',
  styles: `
    .grid {
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 0 16px;
      min-width: 520px;
    }
    .full {
      grid-column: 1 / -1;
    }
    .error {
      color: var(--app-error);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UserDialogComponent {
  private readonly admin = inject(AdminService);
  private readonly dialogRef = inject(MatDialogRef<UserDialogComponent, UserProfile>);
  protected readonly user = inject<UserProfile | null>(MAT_DIALOG_DATA);

  protected readonly roles = Object.entries(ROLE_LABELS) as [Role, string][];
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: [
      { value: this.user?.email ?? '', disabled: this.user !== null },
      [Validators.required, Validators.email],
    ],
    firstName: [this.user?.firstName ?? '', Validators.required],
    lastName: [this.user?.lastName ?? '', Validators.required],
    role: [this.user?.role ?? ('CLAIMS_HANDLER' as Role), Validators.required],
    password: ['', this.user ? [] : [Validators.required, Validators.pattern(PASSWORD_PATTERN)]],
    enabled: [this.user?.enabled ?? true],
  });

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const request: Observable<UserProfile> = this.user
      ? this.admin.updateUser(this.user.id, {
          firstName: value.firstName,
          lastName: value.lastName,
          role: value.role,
          enabled: value.enabled,
        })
      : this.admin.createUser({
          email: value.email,
          firstName: value.firstName,
          lastName: value.lastName,
          role: value.role,
          password: value.password,
        });
    this.saving.set(true);
    this.error.set(null);
    request.subscribe({
      next: (user) => this.dialogRef.close(user),
      error: (error: unknown) => {
        this.saving.set(false);
        this.error.set(problemMessage(error));
      },
    });
  }
}
