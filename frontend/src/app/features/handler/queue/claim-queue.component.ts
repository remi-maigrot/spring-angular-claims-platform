import { CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink } from '@angular/router';
import { catchError, debounceTime, finalize, map, of, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { CLAIM_STATUS_LABELS, CLAIM_STATUSES, CONTRACT_TYPE_LABELS } from '../../../claims/data/claim.labels';
import { ClaimQuery, ClaimStatus, ClaimSummary, ContractType } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import { ClaimTypeLabelPipe } from '../../../claims/ui/claim-labels.pipes';
import { ClaimStatusChipComponent } from '../../../claims/ui/claim-status-chip.component';

type Assignment = 'ALL' | 'MINE' | 'UNASSIGNED';

const OPEN_STATUSES: ClaimStatus[] = ['DECLARED', 'UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'ACCEPTED'];
const PAGE_SIZE = 20;

@Component({
  selector: 'app-claim-queue',
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatButtonToggleModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSelectModule,
    MatSortModule,
    MatTableModule,
    MatTooltipModule,
    ClaimStatusChipComponent,
    ClaimTypeLabelPipe,
  ],
  templateUrl: './claim-queue.component.html',
  styleUrl: './claim-queue.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimQueueComponent {
  private readonly claims = inject(ClaimService);
  private readonly router = inject(Router);
  private readonly notifications = inject(NotificationService);

  protected readonly statuses = CLAIM_STATUSES;
  protected readonly statusLabels = CLAIM_STATUS_LABELS;
  protected readonly contractTypes = Object.entries(CONTRACT_TYPE_LABELS) as [ContractType, string][];
  protected readonly columns = [
    'reference',
    'policyholder',
    'type',
    'declaredAt',
    'estimatedAmount',
    'assignedHandler',
    'status',
  ];

  protected readonly filters = inject(NonNullableFormBuilder).group({
    reference: [''],
    status: [OPEN_STATUSES],
    contractType: [null as ContractType | null],
    assignment: ['ALL' as Assignment],
  });

  protected readonly query = signal<ClaimQuery>(this.buildQuery(0, PAGE_SIZE, 'declaredAt,asc'));
  protected readonly loading = signal(false);
  protected readonly page = toSignal(
    toObservable(this.query).pipe(
      switchMap((query) => {
        this.loading.set(true);
        return this.claims.search(query).pipe(
          catchError((error: unknown) => {
            this.notifications.error(error, 'Impossible de charger la file des sinistres.');
            return of(null);
          }),
          finalize(() => this.loading.set(false)),
        );
      }),
    ),
    { initialValue: null },
  );

  constructor() {
    this.filters.valueChanges
      .pipe(
        debounceTime(300),
        map(() => this.buildQuery(0, this.query().size, this.query().sort)),
        takeUntilDestroyed(),
      )
      .subscribe((query) => this.query.set(query));
  }

  protected changePage(event: PageEvent): void {
    this.query.update((query) => ({ ...query, page: event.pageIndex, size: event.pageSize }));
  }

  protected changeSort(sort: Sort): void {
    const value = sort.direction ? `${sort.active},${sort.direction}` : 'declaredAt,asc';
    this.query.update((query) => ({ ...query, page: 0, sort: value }));
  }

  protected resetFilters(): void {
    this.filters.reset();
  }

  protected open(claim: ClaimSummary): void {
    void this.router.navigate(['/handler/claims', claim.id]);
  }

  private buildQuery(page: number, size: number, sort: string | undefined): ClaimQuery {
    const value = this.filters.getRawValue();
    return {
      page,
      size,
      sort,
      reference: value.reference.trim() || undefined,
      status: value.status,
      contractType: value.contractType ?? undefined,
      assignment: value.assignment,
    };
  }
}
