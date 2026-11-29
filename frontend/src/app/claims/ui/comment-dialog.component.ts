import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

export interface CommentDialogData {
  title: string;
  message?: string;
  label: string;
  confirmLabel: string;
  required: boolean;
}

@Component({
  selector: 'app-comment-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <form [formGroup]="form" (ngSubmit)="confirm()">
      <mat-dialog-content>
        @if (data.message) {
          <p class="message">{{ data.message }}</p>
        }
        <mat-form-field class="full-width">
          <mat-label>{{ data.label }}</mat-label>
          <textarea
            matInput
            formControlName="comment"
            rows="4"
            maxlength="1000"
            data-testid="dialog-comment"
          ></textarea>
          @if (form.controls.comment.hasError('required')) {
            <mat-error>Ce commentaire est obligatoire.</mat-error>
          }
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button mat-button type="button" mat-dialog-close>Annuler</button>
        <button mat-flat-button type="submit" data-testid="dialog-confirm">{{ data.confirmLabel }}</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    .full-width {
      width: 100%;
      min-width: 440px;
    }
    .message {
      margin-top: 0;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CommentDialogComponent {
  protected readonly data = inject<CommentDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<CommentDialogComponent, string>);

  protected readonly form = inject(NonNullableFormBuilder).group({
    comment: ['', this.data.required ? [Validators.required, Validators.pattern(/\S/)] : []],
  });

  protected confirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue().comment.trim());
  }
}
