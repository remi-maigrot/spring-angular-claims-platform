import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { StatusChange } from '../data/claim.models';
import { ClaimStatusChipComponent } from './claim-status-chip.component';

@Component({
  selector: 'app-claim-history',
  standalone: true,
  imports: [DatePipe, MatIconModule, ClaimStatusChipComponent],
  template: `
    <ol class="timeline" aria-label="Historique du dossier">
      @for (change of newestFirst(); track $index) {
        <li class="entry">
          <span class="dot" [class.system]="change.origin === 'SYSTEM'" aria-hidden="true"></span>
          <div class="entry-header">
            <app-claim-status-chip [status]="change.toStatus" />
            <time [attr.datetime]="change.changedAt">{{
              change.changedAt | date: 'dd/MM/yyyy à HH:mm'
            }}</time>
          </div>
          <div class="author">
            @if (change.origin === 'SYSTEM') {
              <mat-icon inline aria-hidden="true">schedule</mat-icon> Traitement automatique
            } @else {
              {{ change.changedBy?.fullName }}
            }
          </div>
          @if (change.comment) {
            <p class="comment">{{ change.comment }}</p>
          }
        </li>
      }
    </ol>
  `,
  styles: `
    .timeline {
      list-style: none;
      margin: 0;
      padding: 0 0 0 16px;
      border-left: 2px solid var(--app-border);
    }
    .entry {
      position: relative;
      padding: 0 0 18px 16px;
    }
    .dot {
      position: absolute;
      left: -24px;
      top: 4px;
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background: var(--app-primary-dark);
      border: 2px solid #fff;
    }
    .dot.system {
      background: var(--app-warning);
    }
    .entry-header {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    time,
    .author {
      color: var(--app-text-muted);
      font-size: 13px;
    }
    .author {
      margin-top: 4px;
    }
    .comment {
      margin: 6px 0 0;
      padding: 8px 12px;
      background: var(--app-background);
      border-radius: 6px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimHistoryComponent {
  readonly history = input.required<StatusChange[]>();

  protected readonly newestFirst = computed(() => [...this.history()].reverse());
}
