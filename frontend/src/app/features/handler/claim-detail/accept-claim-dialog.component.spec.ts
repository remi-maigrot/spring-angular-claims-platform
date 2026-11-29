import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideFrenchLocale } from '../../../core/locale';
import { AcceptClaimDialogComponent, AcceptClaimDialogData } from './accept-claim-dialog.component';

describe('AcceptClaimDialogComponent', () => {
  let fixture: ComponentFixture<AcceptClaimDialogComponent>;
  let dialogRef: jasmine.SpyObj<MatDialogRef<AcceptClaimDialogComponent>>;
  const data: AcceptClaimDialogData = {
    estimatedAmount: 2400,
    deductible: 300,
    ceiling: 20000,
    threshold: 10000,
  };

  beforeEach(() => {
    dialogRef = jasmine.createSpyObj('MatDialogRef', ['close']);
    TestBed.configureTestingModule({
      imports: [AcceptClaimDialogComponent],
      providers: [
        provideNoopAnimations(),
        provideFrenchLocale(),
        { provide: MAT_DIALOG_DATA, useValue: data },
        { provide: MatDialogRef, useValue: dialogRef },
      ],
    });
    fixture = TestBed.createComponent(AcceptClaimDialogComponent);
    fixture.detectChanges();
  });

  function setAssessedAmount(value: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector('[data-testid="assessed-amount"]');
    input.value = value;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  function text(selector: string): string {
    return (fixture.nativeElement as HTMLElement).querySelector(selector)?.textContent?.trim() ?? '';
  }

  it('previews the indemnity net of the deductible, starting from the estimated amount', () => {
    expect(text('[data-testid="indemnity-preview"]')).toMatch(/2\s100,00/);
  });

  it('warns that a second handler must approve an indemnity above the threshold', () => {
    setAssessedAmount('15000');

    expect(text('[data-testid="second-approval-warning"]')).toContain('second gestionnaire');
    expect(text('[data-testid="dialog-confirm"]')).toBe('Soumettre à validation');
  });

  it('returns the assessed amount and comment on confirmation', () => {
    setAssessedAmount('1800.50');

    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('[data-testid="dialog-confirm"]')!
      .click();

    expect(dialogRef.close).toHaveBeenCalledWith({ assessedAmount: 1800.5, comment: '' });
  });
});
