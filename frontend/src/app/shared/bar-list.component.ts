import { DecimalPipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { MatTooltipModule } from '@angular/material/tooltip';

export interface BarDatum {
  label: string;
  value: number;
}

/**
 * Horizontal bars for a single series: one hue, value labels in text color, scale starting at zero.
 * Every bar carries its label and value, so the chart doubles as its own table.
 */
@Component({
  selector: 'app-bar-list',
  standalone: true,
  imports: [DecimalPipe, MatTooltipModule],
  template: `
    <ul class="bars" [attr.aria-label]="caption()">
      @for (bar of bars(); track bar.label) {
        <li [matTooltip]="bar.label + ' : ' + (bar.value | number) + ' ' + unit()" matTooltipPosition="above">
          <span class="label">{{ bar.label }}</span>
          <span class="track">
            <span class="fill" [style.width.%]="bar.ratio * 100"></span>
          </span>
          <span class="value">{{ bar.value | number }}</span>
        </li>
      }
    </ul>
  `,
  styles: `
    .bars {
      list-style: none;
      margin: 0;
      padding: 0;
    }
    li {
      display: grid;
      grid-template-columns: 150px 1fr 48px;
      align-items: center;
      gap: 12px;
      padding: 5px 0;
    }
    .label {
      color: var(--app-text-muted);
      font-size: 13px;
    }
    .track {
      height: 12px;
    }
    .fill {
      display: block;
      height: 100%;
      min-width: 2px;
      background: #3366a8;
      border-radius: 0 4px 4px 0;
    }
    .value {
      text-align: right;
      font-variant-numeric: tabular-nums;
      font-weight: 500;
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class BarListComponent {
  readonly data = input.required<BarDatum[]>();
  readonly caption = input.required<string>();
  readonly unit = input('dossiers');

  protected readonly bars = computed(() => {
    const max = Math.max(1, ...this.data().map((datum) => datum.value));
    return this.data().map((datum) => ({ ...datum, ratio: datum.value / max }));
  });
}
