/**
 * Modelo de trade da Trades API (S01). O JSON usa snake_case.
 *
 * Enunciado: docs/hackerrank-pratica.md#s01--trades-api--45-min
 */
export type TradeType = 'buy' | 'sell';

export interface Trade {
  id: number;
  type: TradeType;
  user_id: number;
  symbol: string;
  shares: number;
  price: number;
  timestamp: number;
}

/** Corpo do POST /trades: o id é gerado pelo servidor. */
export type NewTrade = Omit<Trade, 'id' | 'timestamp'> & { timestamp?: number };

/** Corpo de erro 400 da API: `{ "errors": { "campo": "mensagem" } }`. */
export interface ApiValidationError {
  errors: Record<string, string>;
}
