import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { allByTestId, byTestId, TRADES, typeInto } from '../testing';
import { TradeListComponent } from './trade-list';

describe('F01 TradeListComponent', () => {
  let fixture: ComponentFixture<TradeListComponent>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TradeListComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TradeListComponent);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function respond(body: object): void {
    const req = http.expectOne('/trades');
    expect(req.request.method).toBe('GET');
    req.flush(body);
    fixture.detectChanges();
  }

  describe('visible', () => {
    it('F01_shouldRenderOneTradeItemPerTrade', () => {
      respond(TRADES);

      const items = allByTestId(fixture, 'trade-item');
      expect(items.length).toBe(3);
      expect(items.map((i) => i.textContent)).toEqual([
        expect.stringContaining('ABX'),
        expect.stringContaining('XYZ'),
        expect.stringContaining('ABC'),
      ]);
    });

    it('F01_shouldFilterBySymbolIgnoringCase', () => {
      respond(TRADES);

      typeInto(fixture, 'search', 'abx');
      expect(allByTestId(fixture, 'trade-item').length).toBe(1);
      expect(byTestId(fixture, 'trade-item')?.textContent).toContain('ABX');

      typeInto(fixture, 'search', 'Ab');
      expect(allByTestId(fixture, 'trade-item').length).toBe(2);

      typeInto(fixture, 'search', '');
      expect(allByTestId(fixture, 'trade-item').length).toBe(3);
    });
  });

  describe('hidden', () => {
    it('F01_shouldShowNoResultsWhenListIsEmpty', () => {
      respond([]);

      expect(byTestId(fixture, 'no-results')?.textContent?.trim()).toBe('No results');
      expect(allByTestId(fixture, 'trade-item').length).toBe(0);
      expect(byTestId(fixture, 'loading')).toBeNull();
      expect(byTestId(fixture, 'error')).toBeNull();
    });

    it('F01_shouldShowNoResultsWhenFilterMatchesNothing', () => {
      respond(TRADES);
      expect(byTestId(fixture, 'no-results')).toBeNull();

      typeInto(fixture, 'search', 'zzz');
      expect(byTestId(fixture, 'no-results')?.textContent?.trim()).toBe('No results');
      expect(allByTestId(fixture, 'trade-item').length).toBe(0);
    });

    it('F01_shouldShowLoadingOnlyWhileFetching', () => {
      expect(byTestId(fixture, 'loading')).not.toBeNull();
      expect(byTestId(fixture, 'no-results')).toBeNull();

      respond(TRADES);
      expect(byTestId(fixture, 'loading')).toBeNull();
    });

    it('F01_shouldShowErrorOnHttpFailure', () => {
      const req = http.expectOne('/trades');
      req.flush('boom', { status: 500, statusText: 'Server Error' });
      fixture.detectChanges();

      expect(byTestId(fixture, 'error')).not.toBeNull();
      expect(byTestId(fixture, 'loading')).toBeNull();
      expect(byTestId(fixture, 'no-results')).toBeNull();
      expect(allByTestId(fixture, 'trade-item').length).toBe(0);
    });

    it('F01_shouldNotShowErrorOnSuccess', () => {
      respond(TRADES);
      expect(byTestId(fixture, 'error')).toBeNull();
    });
  });
});
