import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { catchError, debounceTime, filter, finalize, of, startWith, Subject, switchMap } from 'rxjs';
import { Role, ROLE_LABELS, UserProfile } from '../../../core/auth/auth.models';
import { NotificationService } from '../../../core/notification/notification.service';
import { UserQuery } from '../data/admin.models';
import { AdminService } from '../data/admin.service';
import { UserDialogComponent } from './user-dialog.component';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [
    DatePipe,
    ReactiveFormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatSelectModule,
    MatTableModule,
  ],
  templateUrl: './user-list.component.html',
  styleUrl: './user-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UserListComponent {
  private readonly admin = inject(AdminService);
  private readonly dialog = inject(MatDialog);
  private readonly notifications = inject(NotificationService);
  private readonly refresh$ = new Subject<void>();

  protected readonly roles = Object.entries(ROLE_LABELS) as [Role, string][];
  protected readonly columns = ['name', 'email', 'role', 'createdAt', 'enabled', 'actions'];
  protected readonly filters = inject(NonNullableFormBuilder).group({
    search: [''],
    role: [null as Role | null],
  });
  protected readonly query = signal<UserQuery>({ page: 0, size: 20 });
  protected readonly loading = signal(false);
  protected readonly page = toSignal(
    toObservable(this.query).pipe(
      switchMap((query) =>
        this.refresh$.pipe(
          startWith(undefined),
          switchMap(() => {
            this.loading.set(true);
            return this.admin.users(query).pipe(
              catchError((error: unknown) => {
                this.notifications.error(error, 'Impossible de charger les comptes.');
                return of(null);
              }),
              finalize(() => this.loading.set(false)),
            );
          }),
        ),
      ),
    ),
    { initialValue: null },
  );

  constructor() {
    this.filters.valueChanges.pipe(debounceTime(300), takeUntilDestroyed()).subscribe(() => {
      const { search, role } = this.filters.getRawValue();
      this.query.update((query) => ({
        ...query,
        page: 0,
        search: search.trim() || undefined,
        role: role ?? undefined,
      }));
    });
  }

  protected roleLabel(user: UserProfile): string {
    return ROLE_LABELS[user.role];
  }

  protected changePage(event: PageEvent): void {
    this.query.update((query) => ({ ...query, page: event.pageIndex, size: event.pageSize }));
  }

  protected openDialog(user: UserProfile | null): void {
    this.dialog
      .open<UserDialogComponent, UserProfile | null, UserProfile>(UserDialogComponent, { data: user })
      .afterClosed()
      .pipe(filter((saved): saved is UserProfile => saved !== undefined))
      .subscribe((saved) => {
        this.notifications.success(user ? 'Compte mis à jour.' : `Compte créé pour ${saved.email}.`);
        this.refresh$.next();
      });
  }
}
