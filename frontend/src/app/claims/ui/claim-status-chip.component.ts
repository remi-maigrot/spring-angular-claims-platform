import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { ClaimStatus } from '../data/claim.models';
import { ClaimStatusLabelPipe } from './claim-labels.pipes';

@Component({
  selector: 'app-claim-status-chip',
  standalone: true,
  imports: [ClaimStatusLabelPipe],
  template: `<span class="chip" [class]="'chip status-' + status()">{{ status() | claimStatusLabel }}</span>`,
  styles: `
    .chip {
      display: inline-block;
      padding: 2px 10px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;
      line-height: 20px;
      white-space: nowrap;
    }
    .status-DECLARED {
      background: #e8eef7;
      color: #23466e;
    }
    .status-UNDER_REVIEW {
      background: #e3f0fb;
      color: #0b5394;
    }
    .status-DOCUMENTS_REQUESTED {
      background: #fff1d6;
      color: #8a5a00;
    }
    .status-ACCEPTED {
      background: #dff3e6;
      color: #1e7a46;
    }
    .status-REJECTED {
      background: #fbe4e2;
      color: #a1281f;
    }
    .status-INDEMNIFIED {
      background: #d9f2ef;
      color: #0f6b5f;
    }
    .status-CLOSED {
      background: #eceef1;
      color: #4a5260;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimStatusChipComponent {
  readonly status = input.required<ClaimStatus>();
}
