import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable, throwError } from 'rxjs';

import { NewTrade, Trade } from './trade.model';

/**
 * Cliente HTTP da Trades API (Módulo 4 — F01 a F04).
 *
 * Os caminhos são relativos (`/trades`): em desenvolvimento, o `proxy.conf.json` encaminha para
 * o backend em http://localhost:8080.
 *
 * Enunciado: docs/hackerrank-pratica.md#módulo-4--front-end-angulartypescript
 */
@Service()
export class TradeService {
  private readonly http = inject(HttpClient);

  /** F01 — `GET /trades`. */
  list(): Observable<Trade[]> {
    return todo('F01: GET /trades');
  }

  /** F03 — `GET /trades?symbol=<symbol>`. */
  search(symbol: string): Observable<Trade[]> {
    return todo(`F03: GET /trades?symbol=${symbol}`);
  }

  /** F02 — `POST /trades`; o backend responde 201 com o trade criado ou 400 com `{ errors }`. */
  create(trade: NewTrade): Observable<Trade> {
    return todo(`F02: POST /trades ${JSON.stringify(trade)}`);
  }
}

/** Placeholder: um Observable que falha, para os testes quebrarem por asserção e não por exceção. */
function todo<T>(what: string): Observable<T> {
  return throwError(() => new Error(`TODO: ${what}`));
}
