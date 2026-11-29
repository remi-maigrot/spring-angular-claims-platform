import { CurrencyPipe, DatePipe, DecimalPipe, PercentPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { format, parse } from 'date-fns';
import { fr } from 'date-fns/locale';
import { catchError, of, switchMap, tap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { CLAIM_STATUS_LABELS, CONTRACT_TYPE_LABELS } from '../../../claims/data/claim.labels';
import { BarListComponent } from '../../../shared/bar-list.component';
import { ClaimStatistics } from '../data/admin.models';
import { AdminService } from '../data/admin.service';

interface Period {
  from?: string;
  to?: string;
}

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CurrencyPipe,
    DatePipe,
    DecimalPipe,
    PercentPipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressBarModule,
    BarListComponent,
  ],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminDashboardComponent {
  private readonly admin = inject(AdminService);
  private readonly notifications = inject(NotificationService);

  protected readonly periodForm = inject(NonNullableFormBuilder).group({
    from: [null as Date | null],
    to: [null as Date | null],
  });
  private readonly period = signal<Period>({});
  protected readonly loading = signal(true);
  protected readonly statistics = signal<ClaimStatistics | null>(null);

  protected readonly byStatus = computed(
    () =>
      this.statistics()?.byStatus.map((item) => ({
        label: CLAIM_STATUS_LABELS[item.status],
        value: item.count,
      })) ?? [],
  );
  protected readonly byContractType = computed(
    () =>
      this.statistics()?.byContractType.map((item) => ({
        label: CONTRACT_TYPE_LABELS[item.contractType],
        value: item.count,
      })) ?? [],
  );
  protected readonly byMonth = computed(
    () =>
      this.statistics()?.declarationsByMonth.map((item) => ({
        label: format(parse(item.month, 'yyyy-MM', new Date()), 'MMMM yyyy', { locale: fr }),
        value: item.count,
      })) ?? [],
  );

  constructor() {
    toObservable(this.period)
      .pipe(
        tap(() => this.loading.set(true)),
        switchMap((period) =>
          this.admin.statistics(period.from, period.to).pipe(
            catchError((error: unknown) => {
              this.notifications.error(error, 'Impossible de charger les statistiques.');
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((statistics) => {
        this.loading.set(false);
        this.statistics.set(statistics);
      });
  }

  protected applyPeriod(): void {
    const { from, to } = this.periodForm.getRawValue();
    this.period.set({
      from: from ? format(from, 'yyyy-MM-dd') : undefined,
      to: to ? format(to, 'yyyy-MM-dd') : undefined,
    });
  }
}
