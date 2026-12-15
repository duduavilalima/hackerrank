import { Component, signal } from '@angular/core';

import { TradeListComponent } from '../trade-list/trade-list';
import { Trade } from '../trade.model';

/**
 * F04 — Página pai: exibe o {@link TradeListComponent} e, ao clicar num item, o
 * `TradeDetailComponent` com o trade selecionado. O `close` do detalhe o esconde.
 *
 * Rota: `/practice`.
 *
 * Enunciado: docs/hackerrank-pratica.md#f04--comunicação-entre-componentes--15-min
 */
@Component({
  selector: 'app-trades-page',
  // TODO F04: importar TradeDetailComponent
  imports: [TradeListComponent],
  template: `
    <h1>Trades</h1>
    <!-- TODO F04: ouvir (selected) e exibir <app-trade-detail> enquanto houver trade selecionado -->
    <app-trade-list />
  `,
})
export class TradesPageComponent {
  protected readonly selectedTrade = signal<Trade | null>(null);
}
