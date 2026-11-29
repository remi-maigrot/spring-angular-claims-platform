import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { startWith, Subject, switchMap } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { FollowUpExecution } from '../data/admin.models';
import { AdminService } from '../data/admin.service';

@Component({
  selector: 'app-follow-up',
  standalone: true,
  imports: [DatePipe, MatButtonModule, MatIconModule, MatProgressBarModule, MatTableModule, MatTooltipModule],
  templateUrl: './follow-up.component.html',
  styleUrl: './follow-up.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FollowUpComponent {
  private readonly admin = inject(AdminService);
  private readonly notifications = inject(NotificationService);
  private readonly refresh$ = new Subject<void>();

  protected readonly columns = [
    'startTime',
    'trigger',
    'status',
    'closedClaims',
    'remindedClaims',
    'duration',
  ];
  protected readonly running = signal(false);
  protected readonly lastRun = signal<FollowUpExecution | null>(null);
  protected readonly executions = toSignal(
    this.refresh$.pipe(
      startWith(undefined),
      switchMap(() => this.admin.followUpExecutions()),
    ),
    { initialValue: [] as FollowUpExecution[] },
  );

  protected run(): void {
    this.running.set(true);
    this.admin.runFollowUp().subscribe({
      next: (execution) => {
        this.running.set(false);
        this.lastRun.set(execution);
        this.notifications.success(
          `Traitement terminé : ${execution.closedClaims} dossier(s) clos, ${execution.remindedClaims} relance(s).`,
        );
        this.refresh$.next();
      },
      error: (error: unknown) => {
        this.running.set(false);
        this.notifications.error(error);
      },
    });
  }

  protected durationSeconds(execution: FollowUpExecution): string {
    if (!execution.startTime || !execution.endTime) {
      return '–';
    }
    const ms = new Date(execution.endTime).getTime() - new Date(execution.startTime).getTime();
    return `${(ms / 1000).toFixed(1).replace('.', ',')} s`;
  }
}
