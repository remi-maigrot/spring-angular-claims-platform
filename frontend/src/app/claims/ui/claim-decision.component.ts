import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { ClaimDetail } from '../data/claim.models';

@Component({
  selector: 'app-claim-decision',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, MatIconModule],
  template: `
    @let decision = claim().decision;
    <h2>Indemnisation</h2>
    @if (decision.approvalRequestedBy) {
      <p class="pending" role="status" data-testid="pending-approval">
        <mat-icon inline aria-hidden="true">hourglass_top</mat-icon>
        Acceptation proposée par {{ decision.approvalRequestedBy.fullName }} le
        {{ decision.approvalRequestedAt | date: 'dd/MM/yyyy à HH:mm' }}, en attente de validation par un
        second gestionnaire.
      </p>
    }
    <dl>
      <div>
        <dt>Dommages retenus</dt>
        <dd class="amount">{{ decision.assessedAmount | currency: 'EUR' }}</dd>
      </div>
      <div>
        <dt>Franchise</dt>
        <dd class="amount">− {{ claim().contract.deductible | currency: 'EUR' }}</dd>
      </div>
      <div class="total">
        <dt>Indemnité</dt>
        <dd class="amount" data-testid="indemnity-amount">
          {{ decision.indemnityAmount | currency: 'EUR' }}
        </dd>
      </div>
    </dl>
  `,
  styles: `
    h2 {
      font-size: 16px;
      font-weight: 500;
      margin: 0 0 16px;
    }
    dl {
      margin: 0;
      max-width: 360px;
    }
    dl div {
      display: flex;
      justify-content: space-between;
      padding: 3px 0;
    }
    dt {
      color: var(--app-text-muted);
    }
    dd {
      margin: 0;
    }
    .total {
      margin-top: 6px;
      padding-top: 8px;
      border-top: 1px solid var(--app-border);
      font-weight: 500;
    }
    .total dt {
      color: inherit;
    }
    .pending {
      margin: 0 0 16px;
      padding: 10px 12px;
      border-radius: 6px;
      background: #fff1d6;
      color: #5c3c00;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimDecisionComponent {
  readonly claim = input.required<ClaimDetail>();
}
