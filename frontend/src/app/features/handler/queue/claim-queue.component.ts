import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-claim-queue',
  standalone: true,
  template: '<h1>File des sinistres</h1>',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ClaimQueueComponent {}
