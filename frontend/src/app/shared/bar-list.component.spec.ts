import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideFrenchLocale } from '../core/locale';
import { BarListComponent } from './bar-list.component';

describe('BarListComponent', () => {
  it('scales bars against the largest value and prints every value', () => {
    TestBed.configureTestingModule({ providers: [provideNoopAnimations(), provideFrenchLocale()] });
    const fixture = TestBed.createComponent(BarListComponent);
    fixture.componentRef.setInput('caption', 'Sinistres par statut');
    fixture.componentRef.setInput('data', [
      { label: 'Déclaré', value: 40 },
      { label: 'Clos', value: 10 },
    ]);
    fixture.detectChanges();

    const fills: HTMLElement[] = Array.from(fixture.nativeElement.querySelectorAll('.fill'));
    const values: HTMLElement[] = Array.from(fixture.nativeElement.querySelectorAll('.value'));
    expect(fills.map((fill) => fill.style.width)).toEqual(['100%', '25%']);
    expect(values.map((value) => value.textContent?.trim())).toEqual(['40', '10']);
  });
});
