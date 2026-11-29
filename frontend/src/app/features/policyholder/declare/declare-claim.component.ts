import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { Router, RouterLink } from '@angular/router';
import { format, isAfter, isBefore, parseISO, startOfDay } from 'date-fns';
import { catchError, map, of, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { CLAIM_TYPES_BY_CONTRACT } from '../../../claims/data/claim.labels';
import { ClaimType, Contract } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import { ClaimTypeLabelPipe, ContractStatusLabelPipe } from '../../../claims/ui/claim-labels.pipes';
import { DocumentPickerComponent } from '../../../claims/ui/document-picker.component';

export const DESCRIPTION_MIN_LENGTH = 20;
export const DESCRIPTION_MAX_LENGTH = 4000;

function isDeclarable(contract: Contract): boolean {
  return contract.status === 'ACTIVE' || contract.status === 'EXPIRED';
}

@Component({
  selector: 'app-declare-claim',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatSelectModule,
    ClaimTypeLabelPipe,
    ContractStatusLabelPipe,
    DocumentPickerComponent,
  ],
  templateUrl: './declare-claim.component.html',
  styleUrl: './declare-claim.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DeclareClaimComponent {
  private readonly claims = inject(ClaimService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  protected readonly descriptionMaxLength = DESCRIPTION_MAX_LENGTH;
  protected readonly today = startOfDay(new Date());
  protected readonly contracts = toSignal(this.claims.myContracts(), { initialValue: [] as Contract[] });
  protected readonly files = signal<File[]>([]);
  protected readonly submitting = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group(
    {
      contractId: [null as number | null, Validators.required],
      type: [null as ClaimType | null, Validators.required],
      incidentDate: [null as Date | null, Validators.required],
      estimatedAmount: [
        null as number | null,
        [Validators.required, Validators.min(1), Validators.max(9_999_999)],
      ],
      description: [
        '',
        [
          Validators.required,
          Validators.minLength(DESCRIPTION_MIN_LENGTH),
          Validators.maxLength(DESCRIPTION_MAX_LENGTH),
        ],
      ],
    },
    { validators: (group) => this.coverageValidator(group) },
  );

  private readonly contractId = toSignal(this.form.controls.contractId.valueChanges, { initialValue: null });
  protected readonly selectedContract = computed(
    () => this.contracts().find((contract) => contract.id === this.contractId()) ?? null,
  );
  protected readonly claimTypes = computed(() => {
    const contract = this.selectedContract();
    return contract ? CLAIM_TYPES_BY_CONTRACT[contract.type] : [];
  });
  protected readonly minIncidentDate = computed(() => {
    const contract = this.selectedContract();
    return contract ? parseISO(contract.startDate) : null;
  });
  protected readonly maxIncidentDate = computed(() => {
    const contract = this.selectedContract();
    if (!contract) {
      return this.today;
    }
    const coverageEnd = parseISO(contract.coverageEnd);
    return isBefore(coverageEnd, this.today) ? coverageEnd : this.today;
  });

  constructor() {
    this.form.controls.contractId.valueChanges.subscribe(() => this.form.controls.type.reset(null));
  }

  protected isDeclarable(contract: Contract): boolean {
    return isDeclarable(contract);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.submitting.set(true);
    this.claims
      .declare({
        contractId: value.contractId!,
        type: value.type!,
        incidentDate: format(value.incidentDate!, 'yyyy-MM-dd'),
        description: value.description.trim(),
        estimatedAmount: value.estimatedAmount!,
      })
      .pipe(
        switchMap((claim) => {
          const files = this.files();
          if (files.length === 0) {
            return of({ claim, uploadFailed: false });
          }
          return this.claims.uploadDocuments(claim.id, files).pipe(
            map(() => ({ claim, uploadFailed: false })),
            // The claim exists at this point: the user can retry the upload from the claim page.
            catchError(() => of({ claim, uploadFailed: true })),
          );
        }),
      )
      .subscribe({
        next: ({ claim, uploadFailed }) => {
          if (uploadFailed) {
            this.notifications.error(
              null,
              `Sinistre ${claim.reference} déclaré, mais les pièces n'ont pas pu être envoyées. Ajoutez-les depuis le dossier.`,
            );
          } else {
            this.notifications.success(`Sinistre ${claim.reference} déclaré.`);
          }
          void this.router.navigate(['/policyholder/claims', claim.id]);
        },
        error: (error: unknown) => {
          this.submitting.set(false);
          this.notifications.error(error, "La déclaration n'a pas pu être enregistrée.");
        },
      });
  }

  private coverageValidator(group: AbstractControl): ValidationErrors | null {
    const contractId = group.get('contractId')?.value as number | null;
    const incidentDate = group.get('incidentDate')?.value as Date | null;
    const contract = this.contracts().find((candidate) => candidate.id === contractId);
    if (!contract || !incidentDate) {
      return null;
    }
    const outside =
      isBefore(incidentDate, parseISO(contract.startDate)) ||
      isAfter(incidentDate, parseISO(contract.coverageEnd));
    return outside ? { outsideCoverage: true } : null;
  }
}
