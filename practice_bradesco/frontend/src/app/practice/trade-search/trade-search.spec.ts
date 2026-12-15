import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting, TestRequest } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { allByTestId, TRADES, typeInto } from '../testing';
import { TradeSearchComponent } from './trade-search';

/**
 * F03 — O projeto é zoneless (sem zone.js), então no lugar de fakeAsync/tick usamos os
 * timers falsos do Vitest: vi.advanceTimersByTime(ms) faz o papel do tick(ms).
 */
describe('F03 TradeSearchComponent', () => {
  let fixture: ComponentFixture<TradeSearchComponent>;
  let http: HttpTestingController;

  beforeEach(() => {
    vi.useFakeTimers();
    TestBed.configureTestingModule({
      imports: [TradeSearchComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TradeSearchComponent);
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
    vi.useRealTimers();
  });

  const searches = (): TestRequest[] => http.match((r) => r.url === '/trades');

  function tick(ms: number): void {
    vi.advanceTimersByTime(ms);
    fixture.detectChanges();
  }

  describe('visible', () => {
    it('F03_rapidTypingTriggersSingleRequest', () => {
      typeInto(fixture, 'symbol-search', 'A');
      tick(100);
      typeInto(fixture, 'symbol-search', 'AB');
      tick(100);
      typeInto(fixture, 'symbol-search', 'ABX');
      tick(300);

      const reqs = searches();
      expect(reqs.length).toBe(1);
      expect(reqs[0].request.method).toBe('GET');
      expect(reqs[0].request.params.get('symbol')).toBe('ABX');

      reqs[0].flush([TRADES[0]]);
      fixture.detectChanges();
      expect(allByTestId(fixture, 'search-result').length).toBe(1);
    });
  });

  describe('hidden', () => {
    it('F03_waits300msBeforeRequesting', () => {
      typeInto(fixture, 'symbol-search', 'ABX');
      tick(299);
      expect(searches().length).toBe(0);

      tick(1);
      const reqs = searches();
      expect(reqs.length).toBe(1);
      reqs[0].flush([]);
    });

    it('F03_sameTermAfterDebounceDoesNotRequestAgain', () => {
      typeInto(fixture, 'symbol-search', 'AB');
      tick(300);
      const first = searches();
      expect(first.length).toBe(1);
      first[0].flush([TRADES[0], TRADES[2]]);

      typeInto(fixture, 'symbol-search', 'ABX');
      tick(100);
      typeInto(fixture, 'symbol-search', 'AB');
      tick(300);
      expect(searches().length).toBe(0); // distinctUntilChanged
    });

    it('F03_previousInFlightRequestIsCancelled', () => {
      typeInto(fixture, 'symbol-search', 'A');
      tick(300);
      const [first] = searches();
      expect(first).toBeDefined();

      typeInto(fixture, 'symbol-search', 'AB');
      tick(300);
      const [second] = searches();
      expect(second).toBeDefined();

      expect(first.cancelled).toBe(true); // switchMap
      expect(second.request.params.get('symbol')).toBe('AB');

      second.flush([TRADES[0], TRADES[2]]);
      fixture.detectChanges();
      expect(allByTestId(fixture, 'search-result').length).toBe(2);
    });
  });
});
