import { CurrencyPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { indemnityFor } from '../../../claims/domain/indemnity';

export interface AcceptClaimDialogData {
  estimatedAmount: number;
  deductible: number;
  ceiling: number;
  threshold: number;
}

export interface AcceptClaimDialogResult {
  assessedAmount: number;
  comment: string;
}

@Component({
  selector: 'app-accept-claim-dialog',
  standalone: true,
  imports: [
    CurrencyPipe,
    ReactiveFormsModule,
    MatDialogModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
  ],
  templateUrl: './accept-claim-dialog.component.html',
  styleUrl: './accept-claim-dialog.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AcceptClaimDialogComponent {
  protected readonly data = inject<AcceptClaimDialogData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<AcceptClaimDialogComponent, AcceptClaimDialogResult>);

  protected readonly form = inject(NonNullableFormBuilder).group({
    assessedAmount: [
      this.data.estimatedAmount,
      [Validators.required, Validators.min(0), Validators.max(9_999_999)],
    ],
    comment: [''],
  });

  private readonly assessedAmount = toSignal(this.form.controls.assessedAmount.valueChanges, {
    initialValue: this.form.controls.assessedAmount.value,
  });
  protected readonly indemnity = computed(() => {
    const assessed = Number(this.assessedAmount());
    return Number.isFinite(assessed) && assessed >= 0
      ? indemnityFor(assessed, this.data.deductible, this.data.ceiling)
      : null;
  });
  protected readonly needsSecondApproval = computed(() => (this.indemnity() ?? 0) > this.data.threshold);
  protected readonly capped = computed(() => this.indemnity() === this.data.ceiling);

  protected confirm(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { assessedAmount, comment } = this.form.getRawValue();
    this.dialogRef.close({ assessedAmount: Number(assessedAmount), comment: comment.trim() });
  }
}
