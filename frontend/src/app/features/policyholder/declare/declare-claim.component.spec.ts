import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideDateFnsAdapter } from '@angular/material-date-fns-adapter';
import { MAT_DATE_LOCALE } from '@angular/material/core';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter, Router } from '@angular/router';
import { subDays } from 'date-fns';
import { fr } from 'date-fns/locale';
import { of } from 'rxjs';
import { NotificationService } from '../../../core/notification/notification.service';
import { ClaimService } from '../../../claims/data/claim.service';
import { claimDetail, contract } from '../../../claims/data/testing';
import { DeclareClaimComponent } from './declare-claim.component';

// The template reaches these protected members; the tests drive them the same way.
interface ComponentInternals {
  form: DeclareClaimComponent['form'];
  files: DeclareClaimComponent['files'];
  claimTypes: () => string[];
}

describe('DeclareClaimComponent', () => {
  let fixture: ComponentFixture<DeclareClaimComponent>;
  let claims: jasmine.SpyObj<ClaimService>;
  let component: DeclareClaimComponent;

  const access = () => component as unknown as ComponentInternals;

  beforeEach(() => {
    claims = jasmine.createSpyObj<ClaimService>('ClaimService', [
      'myContracts',
      'declare',
      'uploadDocuments',
    ]);
    claims.myContracts.and.returnValue(
      of([
        contract({ id: 1, type: 'AUTO' }),
        contract({
          id: 2,
          type: 'HOME',
          contractNumber: 'HAB-2025-011734',
          insuredObject: 'Appartement T3, Lyon',
        }),
        contract({ id: 3, status: 'TERMINATED', terminatedOn: '2026-01-01', coverageEnd: '2026-01-01' }),
      ]),
    );
    TestBed.configureTestingModule({
      imports: [DeclareClaimComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideDateFnsAdapter(),
        { provide: MAT_DATE_LOCALE, useValue: fr },
        { provide: ClaimService, useValue: claims },
        {
          provide: NotificationService,
          useValue: jasmine.createSpyObj('NotificationService', ['success', 'error']),
        },
      ],
    });
    fixture = TestBed.createComponent(DeclareClaimComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  function fillValidForm(): void {
    access().form.setValue({
      contractId: 1,
      type: 'COLLISION',
      incidentDate: subDays(new Date(), 2),
      estimatedAmount: 1850,
      description: 'Accrochage en marche arrière sur le parking, pare-chocs arrière enfoncé.',
    });
  }

  it('offers only the claim types covered by the selected contract', () => {
    access().form.controls.contractId.setValue(2);

    expect(access().claimTypes()).toEqual(['WATER_DAMAGE', 'FIRE', 'BURGLARY', 'STORM', 'GLASS_BREAKAGE']);
  });

  it('clears the claim type when the contract changes', () => {
    fillValidForm();

    access().form.controls.contractId.setValue(2);

    expect(access().form.controls.type.value).toBeNull();
  });

  it('flags an incident date outside the coverage period', () => {
    fillValidForm();

    access().form.controls.incidentDate.setValue(new Date(2024, 5, 1));

    expect(access().form.hasError('outsideCoverage')).toBeTrue();
  });

  it('does not submit an incomplete declaration', () => {
    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('[data-testid="submit-claim"]')!
      .click();

    expect(claims.declare).not.toHaveBeenCalled();
  });

  it('declares the claim, uploads the selected documents and opens the claim page', () => {
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    claims.declare.and.returnValue(of(claimDetail({ id: 41, reference: 'SIN-2026-000041' })));
    claims.uploadDocuments.and.returnValue(of([]));
    fillValidForm();
    const file = new File(['%PDF-1.4'], 'constat.pdf', { type: 'application/pdf' });
    access().files.set([file]);

    (fixture.nativeElement as HTMLElement)
      .querySelector<HTMLButtonElement>('[data-testid="submit-claim"]')!
      .click();

    expect(claims.declare).toHaveBeenCalledWith(
      jasmine.objectContaining({ contractId: 1, type: 'COLLISION', estimatedAmount: 1850 }),
    );
    expect(claims.uploadDocuments).toHaveBeenCalledWith(41, [file]);
    expect(navigate).toHaveBeenCalledWith(['/policyholder/claims', 41]);
  });
});
