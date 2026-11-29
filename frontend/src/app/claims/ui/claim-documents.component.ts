import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject, input } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { NotificationService } from '../../core/notification/notification.service';
import { ClaimDocument } from '../data/claim.models';
import { ClaimService } from '../data/claim.service';
import { FileSizePipe } from './claim-labels.pipes';

@Component({
  selector: 'app-claim-documents',
  standalone: true,
  imports: [DatePipe, MatButtonModule, MatIconModule, FileSizePipe],
  template: `
    @if (documents().length === 0) {
      <p class="empty">Aucune pièce jointe pour le moment.</p>
    } @else {
      <ul class="documents">
        @for (document of documents(); track document.id) {
          <li>
            <mat-icon aria-hidden="true">{{
              document.contentType === 'application/pdf' ? 'picture_as_pdf' : 'image'
            }}</mat-icon>
            <div class="meta">
              <span class="name">{{ document.fileName }}</span>
              <span class="details">
                {{ document.sizeBytes | fileSize }} · ajouté le
                {{ document.uploadedAt | date: 'dd/MM/yyyy' }} par
                {{ document.uploadedBy.fullName }}
              </span>
            </div>
            <button
              mat-icon-button
              type="button"
              (click)="download(document)"
              [attr.aria-label]="'Télécharger ' + document.fileName"
            >
              <mat-icon>download</mat-icon>
            </button>
          </li>
        }
      </ul>
    }
  `,
  styles: `
    .documents {
      list-style: none;
      margin: 0;
      padding: 0;
    }
    li {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 8px 0;
      border-bottom: 1px solid var(--app-border);
    }
    li:last-child {
      border-bottom: none;
    }
    .meta {
      flex: 1;
      display: flex;
      flex-direction: column;
      min-width: 0;
    }
    .name {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    .details,
    .empty {
      color: var(--app-text-muted);
      font-size: 13px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimDocumentsComponent {
  private readonly claims = inject(ClaimService);
  private readonly notifications = inject(NotificationService);

  readonly claimId = input.required<number>();
  readonly documents = input.required<ClaimDocument[]>();

  protected download(document: ClaimDocument): void {
    this.claims.downloadDocument(this.claimId(), document.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const link = Object.assign(window.document.createElement('a'), {
          href: url,
          download: document.fileName,
        });
        link.click();
        URL.revokeObjectURL(url);
      },
      error: (error: unknown) => this.notifications.error(error, 'Téléchargement impossible.'),
    });
  }
}
