import { ChangeDetectionStrategy, Component, model, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { FileSizePipe } from './claim-labels.pipes';

export const ACCEPTED_DOCUMENT_TYPES = ['application/pdf', 'image/jpeg', 'image/png'];
export const MAX_DOCUMENT_SIZE = 10 * 1024 * 1024;

/** Client-side checks only spare the user a round trip; the server validates file contents. */
export function documentProblem(file: File): string | null {
  if (!ACCEPTED_DOCUMENT_TYPES.includes(file.type)) {
    return `${file.name} : seuls les PDF, JPEG et PNG sont acceptés.`;
  }
  if (file.size > MAX_DOCUMENT_SIZE) {
    return `${file.name} : le fichier dépasse 10 Mo.`;
  }
  return null;
}

@Component({
  selector: 'app-document-picker',
  standalone: true,
  imports: [MatButtonModule, MatIconModule, FileSizePipe],
  template: `
    <input
      #input
      type="file"
      multiple
      hidden
      accept=".pdf,.jpg,.jpeg,.png"
      (change)="add(input.files); input.value = ''"
      data-testid="document-input"
    />
    <button mat-stroked-button type="button" (click)="input.click()">
      <mat-icon>attach_file</mat-icon>
      Ajouter des pièces
    </button>
    <span class="hint">PDF, JPEG ou PNG, 10 Mo maximum par fichier.</span>
    @for (problem of problems(); track problem) {
      <p class="problem" role="alert">{{ problem }}</p>
    }
    @if (files().length) {
      <ul class="files">
        @for (file of files(); track file.name) {
          <li>
            <mat-icon aria-hidden="true">description</mat-icon>
            <span class="name">{{ file.name }}</span>
            <span class="size">{{ file.size | fileSize }}</span>
            <button
              mat-icon-button
              type="button"
              (click)="remove(file)"
              [attr.aria-label]="'Retirer ' + file.name"
            >
              <mat-icon>close</mat-icon>
            </button>
          </li>
        }
      </ul>
    }
  `,
  styles: `
    :host {
      display: block;
    }
    .hint {
      margin-left: 12px;
      color: var(--app-text-muted);
      font-size: 13px;
    }
    .problem {
      color: var(--app-error);
      margin: 8px 0 0;
    }
    .files {
      list-style: none;
      padding: 0;
      margin: 12px 0 0;
    }
    li {
      display: flex;
      align-items: center;
      gap: 8px;
    }
    .name {
      flex: 1;
    }
    .size {
      color: var(--app-text-muted);
      font-size: 13px;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DocumentPickerComponent {
  readonly files = model<File[]>([]);
  protected readonly problems = signal<string[]>([]);

  protected add(selection: FileList | null): void {
    const candidates = Array.from(selection ?? []);
    const problems = candidates.map(documentProblem).filter((problem): problem is string => problem !== null);
    const accepted = candidates.filter((file) => documentProblem(file) === null);
    const known = new Set(this.files().map((file) => file.name));
    this.problems.set(problems);
    this.files.set([...this.files(), ...accepted.filter((file) => !known.has(file.name))]);
  }

  protected remove(file: File): void {
    this.files.set(this.files().filter((candidate) => candidate !== file));
  }
}
