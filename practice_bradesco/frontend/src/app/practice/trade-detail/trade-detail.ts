import { Component, input, output } from '@angular/core';

import { Trade } from '../trade.model';

/**
 * F04 — Detalhe de um trade · 15 min.
 *
 * Recebe `trade` (input) e emite `close` (output) ao clicar em `data-test-id="close"`.
 * Exiba ao menos `symbol`, `type`, `shares`, `price` e `user_id` dentro de
 * `data-test-id="trade-detail"`.
 *
 * Enunciado: docs/hackerrank-pratica.md#f04--comunicação-entre-componentes--15-min
 */
@Component({
  selector: 'app-trade-detail',
  template: `
    <section data-test-id="trade-detail">
      <!-- TODO F04: exibir os dados do trade -->
      <!-- TODO F04: emitir close ao clicar -->
      <button data-test-id="close" type="button">Close</button>
    </section>
  `,
})
export class TradeDetailComponent {
  readonly trade = input.required<Trade>();
  readonly close = output<void>();
}
