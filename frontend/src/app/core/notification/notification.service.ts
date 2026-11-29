import { inject, Injectable } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { problemMessage } from '../http/problem-detail';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.snackBar.open(message, 'Fermer', {
      duration: 4000,
      panelClass: 'snack-success',
    });
  }

  error(error: unknown, fallback?: string): void {
    this.snackBar.open(problemMessage(error, fallback), 'Fermer', {
      duration: 8000,
      panelClass: 'snack-error',
    });
  }
}
