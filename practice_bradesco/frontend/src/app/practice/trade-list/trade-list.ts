import { Component, inject, output, signal } from '@angular/core';

import { Trade } from '../trade.model';
import { TradeService } from '../trade.service';

/**
 * F01 — Lista de trades com filtro · 30 min.
 *
 * Busca `GET /trades` via {@link TradeService} ao iniciar.
 * - `data-test-id="search"` filtra por `symbol`, sem diferenciar maiúsculas e minúsculas;
 * - cada item tem `data-test-id="trade-item"`;
 * - lista vazia mostra `data-test-id="no-results"` com o texto `No results`;
 * - enquanto carrega, mostra `data-test-id="loading"`;
 * - em erro HTTP, mostra `data-test-id="error"`.
 *
 * F04: ao clicar num item, emite `selected` com o trade.
 *
 * Enunciado: docs/hackerrank-pratica.md#f01--lista-de-trades-com-filtro--30-min
 */
@Component({
  selector: 'app-trade-list',
  template: `
    <!-- TODO F01: carregar os trades, filtrar e exibir cada bloco abaixo só no estado certo -->
    <label>
      Symbol
      <input data-test-id="search" type="search" />
    </label>

    <p data-test-id="loading">Loading...</p>
    <p data-test-id="error" role="alert">Could not load trades</p>
    <p data-test-id="no-results">No results</p>

    <ul>
      @for (trade of trades(); track trade.id) {
        <!-- TODO F04: emitir selected ao clicar -->
        <li data-test-id="trade-item">{{ trade.symbol }}</li>
      }
    </ul>
  `,
})
export class TradeListComponent {
  private readonly tradeService = inject(TradeService);

  protected readonly trades = signal<Trade[]>([]);

  /** F04 — trade clicado na lista. */
  readonly selected = output<Trade>();
}
