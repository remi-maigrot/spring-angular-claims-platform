import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { ClaimDetail } from '../data/claim.models';
import { ClaimDocumentsComponent } from './claim-documents.component';
import { ClaimHistoryComponent } from './claim-history.component';
import { ClaimTypeLabelPipe, ContractTypeLabelPipe } from './claim-labels.pipes';
import { ClaimStatusChipComponent } from './claim-status-chip.component';

/** Read-only view of a claim shared by policyholders and handlers; role-specific commands are projected. */
@Component({
  selector: 'app-claim-detail-view',
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    MatIconModule,
    ClaimStatusChipComponent,
    ClaimHistoryComponent,
    ClaimDocumentsComponent,
    ClaimTypeLabelPipe,
    ContractTypeLabelPipe,
  ],
  templateUrl: './claim-detail-view.component.html',
  styleUrl: './claim-detail-view.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimDetailViewComponent {
  readonly claim = input.required<ClaimDetail>();
}
