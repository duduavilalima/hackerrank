import { Component, inject, signal } from '@angular/core';

import { Trade } from '../trade.model';
import { TradeService } from '../trade.service';

/**
 * F03 — Busca com debounce (RxJS) · 20 min.
 *
 * O input chama `GET /trades?symbol=` com `debounceTime(300)`, `distinctUntilChanged` e
 * `switchMap`:
 * - digitar rápido "A", "AB", "ABX" dispara uma única requisição;
 * - uma requisição anterior em voo é cancelada.
 *
 * Enunciado: docs/hackerrank-pratica.md#f03--busca-com-debounce-rxjs--20-min
 */
@Component({
  selector: 'app-trade-search',
  template: `
    <label>
      Search by symbol
      <input #box data-test-id="symbol-search" type="search" (input)="onSearch(box.value)" />
    </label>
    <ul>
      @for (trade of results(); track trade.id) {
        <li data-test-id="search-result">{{ trade.symbol }}</li>
      }
    </ul>
  `,
})
export class TradeSearchComponent {
  private readonly tradeService = inject(TradeService);

  protected readonly results = signal<Trade[]>([]);

  onSearch(term: string): void {
    // TODO F03: alimentar um fluxo RxJS com debounceTime(300), distinctUntilChanged e switchMap
  }
}
