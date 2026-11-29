import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { catchError, filter, of, startWith, Subject, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { ClaimDetail } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import { ClaimDecisionComponent } from '../../../claims/ui/claim-decision.component';
import { ClaimDetailViewComponent } from '../../../claims/ui/claim-detail-view.component';
import { CommentDialogComponent, CommentDialogData } from '../../../claims/ui/comment-dialog.component';
import { DocumentPickerComponent } from '../../../claims/ui/document-picker.component';

@Component({
  selector: 'app-policyholder-claim-detail',
  standalone: true,
  imports: [
    DatePipe,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    ClaimDetailViewComponent,
    ClaimDecisionComponent,
    DocumentPickerComponent,
  ],
  templateUrl: './policyholder-claim-detail.component.html',
  styleUrl: './policyholder-claim-detail.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PolicyholderClaimDetailComponent {
  private readonly claims = inject(ClaimService);
  private readonly notifications = inject(NotificationService);
  private readonly dialog = inject(MatDialog);
  private readonly reload$ = new Subject<void>();

  readonly id = input.required<string>();

  protected readonly files = signal<File[]>([]);
  protected readonly uploading = signal(false);
  protected readonly notFound = signal(false);
  protected readonly claim = toSignal(
    toObservable(this.id).pipe(
      switchMap((id) =>
        this.reload$.pipe(
          startWith(undefined),
          switchMap(() =>
            this.claims.get(Number(id)).pipe(
              catchError(() => {
                this.notFound.set(true);
                return of(null);
              }),
            ),
          ),
        ),
      ),
    ),
    { initialValue: null as ClaimDetail | null },
  );
  protected readonly canUpload = computed(
    () => this.claim()?.allowedActions.includes('UPLOAD_DOCUMENTS') ?? false,
  );
  protected readonly canSubmit = computed(
    () => this.claim()?.allowedActions.includes('SUBMIT_DOCUMENTS') ?? false,
  );
  protected readonly hasDecision = computed(() => this.claim()?.decision.indemnityAmount != null);
  protected readonly documentsRequest = computed(() => {
    const claim = this.claim();
    if (claim?.status !== 'DOCUMENTS_REQUESTED') {
      return null;
    }
    return claim.history.findLast((change) => change.toStatus === 'DOCUMENTS_REQUESTED') ?? null;
  });

  protected submitDocuments(claimId: number): void {
    this.dialog
      .open<CommentDialogComponent, CommentDialogData, string>(CommentDialogComponent, {
        data: {
          title: 'Transmettre ma réponse au gestionnaire',
          message: 'Vérifiez que toutes les pièces demandées ont été ajoutées au dossier.',
          label: 'Message au gestionnaire (facultatif)',
          confirmLabel: 'Transmettre',
          required: false,
        },
      })
      .afterClosed()
      .pipe(
        filter((comment): comment is string => comment !== undefined),
        switchMap((comment) => this.claims.execute(claimId, 'documents-submission', comment)),
      )
      .subscribe({
        next: () => {
          this.notifications.success('Votre réponse a été transmise au gestionnaire.');
          this.reload$.next();
        },
        error: (error: unknown) => this.notifications.error(error),
      });
  }

  protected upload(claimId: number): void {
    this.uploading.set(true);
    this.claims.uploadDocuments(claimId, this.files()).subscribe({
      next: (documents) => {
        this.uploading.set(false);
        this.files.set([]);
        this.notifications.success(
          documents.length > 1 ? 'Pièces ajoutées au dossier.' : 'Pièce ajoutée au dossier.',
        );
        this.reload$.next();
      },
      error: (error: unknown) => {
        this.uploading.set(false);
        this.notifications.error(error);
      },
    });
  }
}
