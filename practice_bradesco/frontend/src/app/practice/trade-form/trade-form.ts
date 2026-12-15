import { Component, inject, output } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

import { Trade } from '../trade.model';
import { TradeService } from '../trade.service';

/**
 * F02 — Formulário reativo de novo trade · 30 min.
 *
 * Mesmos campos e validações do S01: `type` ∈ {buy, sell}; `user_id` obrigatório;
 * `symbol` não vazio; `shares` entre 1 e 100; `price` > 0.
 * - `data-test-id="submit"` fica desabilitado enquanto o formulário for inválido;
 * - cada campo inválido e tocado mostra `data-test-id="error-<campo>"`;
 * - no 201, emite `created` com o trade e limpa o formulário;
 * - no 400, mostra as mensagens vindas do backend (`{ errors: { campo: mensagem } }`).
 *
 * Enunciado: docs/hackerrank-pratica.md#f02--formulário-reativo-de-novo-trade--30-min
 */
@Component({
  selector: 'app-trade-form',
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()">
      <label>
        Type
        <select formControlName="type" data-test-id="input-type">
          <option value="buy">buy</option>
          <option value="sell">sell</option>
        </select>
      </label>
      <!-- TODO F02: exibir só quando o campo estiver inválido e tocado -->
      <span data-test-id="error-type">Type must be buy or sell</span>

      <label>
        User id
        <input formControlName="user_id" type="number" data-test-id="input-user_id" />
      </label>
      <span data-test-id="error-user_id">User id is required</span>

      <label>
        Symbol
        <input formControlName="symbol" data-test-id="input-symbol" />
      </label>
      <span data-test-id="error-symbol">Symbol is required</span>

      <label>
        Shares
        <input formControlName="shares" type="number" data-test-id="input-shares" />
      </label>
      <span data-test-id="error-shares">Shares must be between 1 and 100</span>

      <label>
        Price
        <input formControlName="price" type="number" data-test-id="input-price" />
      </label>
      <span data-test-id="error-price">Price must be greater than 0</span>

      <!-- TODO F02: mensagens do backend (400) -->

      <!-- TODO F02: desabilitar enquanto o formulário for inválido -->
      <button data-test-id="submit" type="submit">Create</button>
    </form>
  `,
})
export class TradeFormComponent {
  private readonly tradeService = inject(TradeService);

  // TODO F02: validações (as mesmas do S01)
  readonly form = new FormGroup({
    type: new FormControl<string>('', { nonNullable: true }),
    user_id: new FormControl<number | null>(null),
    symbol: new FormControl<string>('', { nonNullable: true }),
    shares: new FormControl<number | null>(null),
    price: new FormControl<number | null>(null),
  });

  /** Emitido com o trade criado (201). */
  readonly created = output<Trade>();

  submit(): void {
    // TODO F02: POST /trades; 201 → emitir created e limpar; 400 → exibir erros do backend
  }
}
