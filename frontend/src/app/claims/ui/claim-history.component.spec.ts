import { TestBed } from '@angular/core/testing';
import { ClaimHistoryComponent } from './claim-history.component';

describe('ClaimHistoryComponent', () => {
  it('lists the most recent change first and labels automatic transitions', () => {
    const fixture = TestBed.createComponent(ClaimHistoryComponent);
    fixture.componentRef.setInput('history', [
      {
        fromStatus: null,
        toStatus: 'DECLARED',
        changedBy: { id: 5, fullName: 'Claire Dubois' },
        origin: 'USER',
        changedAt: '2026-10-01T09:00:00Z',
        comment: null,
      },
      {
        fromStatus: 'DOCUMENTS_REQUESTED',
        toStatus: 'CLOSED',
        changedBy: null,
        origin: 'SYSTEM',
        changedAt: '2026-11-01T02:00:00Z',
        comment: 'Clôture automatique : pièces non reçues sous 30 jours.',
      },
    ]);
    fixture.detectChanges();

    const entries: HTMLElement[] = Array.from(fixture.nativeElement.querySelectorAll('li'));
    expect(entries.length).toBe(2);
    expect(entries[0].textContent).toContain('Clos');
    expect(entries[0].textContent).toContain('Traitement automatique');
    expect(entries[1].textContent).toContain('Claire Dubois');
  });
});
