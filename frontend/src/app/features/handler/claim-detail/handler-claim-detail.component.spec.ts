import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { provideFrenchLocale } from '../../../core/locale';
import { NotificationService } from '../../../core/notification/notification.service';
import { ClaimDetail } from '../../../claims/data/claim.models';
import { ClaimService } from '../../../claims/data/claim.service';
import { claimDetail } from '../../../claims/data/testing';
import { HandlerClaimDetailComponent } from './handler-claim-detail.component';

describe('HandlerClaimDetailComponent', () => {
  let fixture: ComponentFixture<HandlerClaimDetailComponent>;
  let claims: jasmine.SpyObj<ClaimService>;
  let dialog: jasmine.SpyObj<MatDialog>;

  function render(claim: ClaimDetail): void {
    claims.get.and.returnValue(of(claim));
    fixture = TestBed.createComponent(HandlerClaimDetailComponent);
    fixture.componentRef.setInput('id', String(claim.id));
    fixture.detectChanges();
    // The first pass emits the route id, the second renders the loaded claim.
    fixture.detectChanges();
  }

  function button(testId: string): HTMLButtonElement | null {
    return (fixture.nativeElement as HTMLElement).querySelector(`[data-testid="${testId}"]`);
  }

  beforeEach(() => {
    claims = jasmine.createSpyObj<ClaimService>('ClaimService', [
      'get',
      'execute',
      'accept',
      'downloadDocument',
    ]);
    dialog = jasmine.createSpyObj<MatDialog>('MatDialog', ['open']);
    TestBed.configureTestingModule({
      imports: [HandlerClaimDetailComponent],
      providers: [
        provideRouter([]),
        provideNoopAnimations(),
        provideFrenchLocale(),
        { provide: ClaimService, useValue: claims },
        { provide: MatDialog, useValue: dialog },
        {
          provide: NotificationService,
          useValue: jasmine.createSpyObj('NotificationService', ['success', 'error']),
        },
      ],
    });
  });

  it('shows only the commands allowed by the server', () => {
    render(claimDetail({ allowedActions: ['REQUEST_DOCUMENTS', 'ACCEPT', 'REJECT'] }));

    expect(button('action-accept')).not.toBeNull();
    expect(button('action-reject')).not.toBeNull();
    expect(button('action-assign')).toBeNull();
    expect(button('action-close')).toBeNull();
  });

  it('takes charge of an unassigned claim and displays the updated status', () => {
    render(claimDetail({ status: 'DECLARED', assignedHandler: null, allowedActions: ['ASSIGN'] }));
    claims.execute.and.returnValue(of(claimDetail({ status: 'UNDER_REVIEW', allowedActions: ['ACCEPT'] })));

    button('action-assign')!.click();
    fixture.detectChanges();

    expect(claims.execute).toHaveBeenCalledWith(12, 'assignment');
    expect(button('action-assign')).toBeNull();
    expect(button('action-accept')).not.toBeNull();
  });

  it('sends the comment typed in the dialog with the rejection', () => {
    render(claimDetail({ allowedActions: ['REJECT'] }));
    dialog.open.and.returnValue({ afterClosed: () => of('Sinistre antérieur à la souscription.') } as never);
    claims.execute.and.returnValue(of(claimDetail({ status: 'REJECTED', allowedActions: ['CLOSE'] })));

    button('action-reject')!.click();

    expect(claims.execute).toHaveBeenCalledWith(12, 'rejection', 'Sinistre antérieur à la souscription.');
  });

  it('does nothing when the dialog is cancelled', () => {
    render(claimDetail({ allowedActions: ['REJECT'] }));
    dialog.open.and.returnValue({ afterClosed: () => of(undefined) } as never);

    button('action-reject')!.click();

    expect(claims.execute).not.toHaveBeenCalled();
  });
});
