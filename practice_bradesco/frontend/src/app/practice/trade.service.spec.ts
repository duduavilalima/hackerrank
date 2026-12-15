import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { TRADES } from './testing';
import { Trade } from './trade.model';
import { TradeService } from './trade.service';

describe('TradeService (F01–F03)', () => {
  let service: TradeService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(TradeService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  describe('visible', () => {
    it('F01_listShouldGetTrades', () => {
      let result: Trade[] | undefined;
      service.list().subscribe({ next: (t) => (result = t), error: () => undefined });

      const req = http.expectOne('/trades');
      expect(req.request.method).toBe('GET');
      req.flush(TRADES);
      expect(result).toEqual(TRADES);
    });

    it('F02_createShouldPostTrade', () => {
      const body = { type: 'buy' as const, user_id: 23, symbol: 'ABX', shares: 30, price: 134 };
      let result: Trade | undefined;
      service.create(body).subscribe({ next: (t) => (result = t), error: () => undefined });

      const req = http.expectOne('/trades');
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(expect.objectContaining(body));
      req.flush(TRADES[0], { status: 201, statusText: 'Created' });
      expect(result).toEqual(TRADES[0]);
    });
  });

  describe('hidden', () => {
    it('F03_searchShouldSendSymbolAsQueryParam', () => {
      service.search('ABX').subscribe({ error: () => undefined });

      const req = http.expectOne((r) => r.url === '/trades' && r.params.get('symbol') === 'ABX');
      expect(req.request.method).toBe('GET');
      req.flush([TRADES[0]]);
    });
  });
});
