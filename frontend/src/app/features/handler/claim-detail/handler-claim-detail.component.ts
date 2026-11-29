import { ChangeDetectionStrategy, Component, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { filter, Observable, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { ClaimAction, ClaimCommand, ClaimDetail } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import { ClaimDecisionComponent } from '../../../claims/ui/claim-decision.component';
import { ClaimDetailViewComponent } from '../../../claims/ui/claim-detail-view.component';
import { CommentDialogComponent, CommentDialogData } from '../../../claims/ui/comment-dialog.component';
import {
  AcceptClaimDialogComponent,
  AcceptClaimDialogData,
  AcceptClaimDialogResult,
} from './accept-claim-dialog.component';

interface CommentCommand {
  command: ClaimCommand;
  dialog: CommentDialogData;
  success: string;
}

const COMMENT_COMMANDS: Partial<Record<ClaimAction, CommentCommand>> = {
  REQUEST_DOCUMENTS: {
    command: 'documents-request',
    dialog: {
      title: 'Demander des pièces complémentaires',
      message: "L'assuré verra ce message sur son dossier.",
      label: 'Pièces attendues',
      confirmLabel: 'Envoyer la demande',
      required: true,
    },
    success: 'Demande de pièces envoyée.',
  },
  APPROVE_ACCEPTANCE: {
    command: 'acceptance/approval',
    dialog: {
      title: "Valider l'acceptation",
      message: "Vous confirmez le montant d'indemnisation proposé par votre collègue.",
      label: 'Commentaire (facultatif)',
      confirmLabel: 'Valider',
      required: false,
    },
    success: 'Acceptation validée.',
  },
  REJECT: {
    command: 'rejection',
    dialog: {
      title: 'Refuser le sinistre',
      message: "Le motif est communiqué à l'assuré.",
      label: 'Motif du refus',
      confirmLabel: 'Refuser',
      required: true,
    },
    success: 'Sinistre refusé.',
  },
  MARK_INDEMNIFIED: {
    command: 'indemnification',
    dialog: {
      title: "Enregistrer le versement de l'indemnité",
      label: 'Référence du virement ou commentaire (facultatif)',
      confirmLabel: 'Enregistrer',
      required: false,
    },
    success: 'Indemnisation enregistrée.',
  },
  CLOSE: {
    command: 'closure',
    dialog: {
      title: 'Clore le dossier',
      label: 'Commentaire (facultatif)',
      confirmLabel: 'Clore',
      required: false,
    },
    success: 'Dossier clos.',
  },
};

@Component({
  selector: 'app-handler-claim-detail',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    ClaimDetailViewComponent,
    ClaimDecisionComponent,
  ],
  templateUrl: './handler-claim-detail.component.html',
  styleUrl: './handler-claim-detail.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HandlerClaimDetailComponent {
  private readonly claims = inject(ClaimService);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);

  readonly id = input.required<string>();

  protected readonly claim = signal<ClaimDetail | null>(null);
  protected readonly notFound = signal(false);
  protected readonly busy = signal(false);
  protected readonly can = computed(() => new Set(this.claim()?.allowedActions ?? []));
  protected readonly hasDecision = computed(() => this.claim()?.decision.indemnityAmount != null);

  constructor() {
    toObservable(this.id)
      .pipe(
        switchMap((id) => this.claims.get(Number(id))),
        takeUntilDestroyed(),
      )
      .subscribe({
        next: (claim) => this.claim.set(claim),
        error: () => this.notFound.set(true),
      });
  }

  protected assign(claim: ClaimDetail): void {
    this.run(this.claims.execute(claim.id, 'assignment'), 'Dossier pris en charge.');
  }

  protected withComment(claim: ClaimDetail, action: ClaimAction): void {
    const command = COMMENT_COMMANDS[action];
    if (!command) {
      return;
    }
    this.dialog
      .open<CommentDialogComponent, CommentDialogData, string>(CommentDialogComponent, {
        data: command.dialog,
      })
      .afterClosed()
      .pipe(filter((comment): comment is string => comment !== undefined))
      .subscribe((comment) =>
        this.run(this.claims.execute(claim.id, command.command, comment), command.success),
      );
  }

  protected accept(claim: ClaimDetail): void {
    this.dialog
      .open<AcceptClaimDialogComponent, AcceptClaimDialogData, AcceptClaimDialogResult>(
        AcceptClaimDialogComponent,
        {
          data: {
            estimatedAmount: claim.estimatedAmount,
            deductible: claim.contract.deductible,
            ceiling: claim.contract.coverageCeiling,
            threshold: claim.decision.secondApprovalThreshold,
          },
        },
      )
      .afterClosed()
      .pipe(
        filter((result): result is AcceptClaimDialogResult => result !== undefined),
        switchMap((result) => {
          this.busy.set(true);
          return this.claims.accept(claim.id, result.assessedAmount, result.comment);
        }),
      )
      .subscribe({
        next: (updated) => {
          this.busy.set(false);
          this.claim.set(updated);
          this.notifications.success(
            updated.status === 'ACCEPTED'
              ? 'Sinistre accepté.'
              : "Acceptation soumise à la validation d'un second gestionnaire.",
          );
        },
        error: (error: unknown) => {
          this.busy.set(false);
          this.notifications.error(error);
        },
      });
  }

  private run(request: Observable<ClaimDetail>, success: string): void {
    this.busy.set(true);
    request.subscribe({
      next: (updated) => {
        this.busy.set(false);
        this.claim.set(updated);
        this.notifications.success(success);
      },
      error: (error: unknown) => {
        this.busy.set(false);
        this.notifications.error(error);
      },
    });
  }
}
