import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-policyholder-dashboard',
  standalone: true,
  template: '<h1>Mes dossiers</h1>',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PolicyholderDashboardComponent {}
