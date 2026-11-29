import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { Router, RouterLink } from '@angular/router';
import { catchError, finalize, of, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { ClaimQuery, ClaimSummary } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import {
  ClaimTypeLabelPipe,
  ContractStatusLabelPipe,
  ContractTypeLabelPipe,
} from '../../../claims/ui/claim-labels.pipes';
import { ClaimStatusChipComponent } from '../../../claims/ui/claim-status-chip.component';

@Component({
  selector: 'app-policyholder-dashboard',
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    RouterLink,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatPaginatorModule,
    MatProgressBarModule,
    ClaimStatusChipComponent,
    ClaimTypeLabelPipe,
    ContractTypeLabelPipe,
    ContractStatusLabelPipe,
  ],
  templateUrl: './policyholder-dashboard.component.html',
  styleUrl: './policyholder-dashboard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PolicyholderDashboardComponent {
  private readonly claims = inject(ClaimService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  protected readonly columns = ['reference', 'contract', 'type', 'incidentDate', 'estimatedAmount', 'status'];
  protected readonly loading = signal(true);
  protected readonly query = signal<ClaimQuery>({ page: 0, size: 10, sort: 'declaredAt,desc' });

  protected readonly contracts = toSignal(this.claims.myContracts(), { initialValue: [] });
  protected readonly page = toSignal(
    toObservable(this.query).pipe(
      switchMap((query) => {
        this.loading.set(true);
        return this.claims.search(query).pipe(
          catchError((error: unknown) => {
            this.notifications.error(error, 'Impossible de charger vos dossiers.');
            return of(null);
          }),
          finalize(() => this.loading.set(false)),
        );
      }),
    ),
    { initialValue: null },
  );

  protected changePage(event: PageEvent): void {
    this.query.update((query) => ({ ...query, page: event.pageIndex, size: event.pageSize }));
  }

  protected open(claim: ClaimSummary): void {
    void this.router.navigate(['/policyholder/claims', claim.id]);
  }
}
