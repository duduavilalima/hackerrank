import { ComponentFixture } from '@angular/core/testing';

import { Trade } from './trade.model';

/** Utilitários compartilhados pelos specs de prática (F01–F04). */
export const TRADES: Trade[] = [
  { id: 1, type: 'buy', user_id: 23, symbol: 'ABX', shares: 30, price: 134, timestamp: 1531522701000 },
  { id: 2, type: 'sell', user_id: 24, symbol: 'XYZ', shares: 10, price: 50, timestamp: 1531522702000 },
  { id: 3, type: 'buy', user_id: 25, symbol: 'ABC', shares: 5, price: 12.5, timestamp: 1531522703000 },
];

export function byTestId<T>(fixture: ComponentFixture<T>, id: string): HTMLElement | null {
  return (fixture.nativeElement as HTMLElement).querySelector(`[data-test-id="${id}"]`);
}

export function allByTestId<T>(fixture: ComponentFixture<T>, id: string): HTMLElement[] {
  return Array.from((fixture.nativeElement as HTMLElement).querySelectorAll(`[data-test-id="${id}"]`));
}

export function typeInto<T>(fixture: ComponentFixture<T>, id: string, value: string): void {
  const input = byTestId(fixture, id) as HTMLInputElement;
  input.value = value;
  input.dispatchEvent(new Event('input'));
  fixture.detectChanges();
}
