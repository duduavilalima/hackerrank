import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { byTestId, TRADES } from '../testing';
import { Trade } from '../trade.model';
import { TradeFormComponent } from './trade-form';

const VALID = { type: 'buy', user_id: 23, symbol: 'ABX', shares: 30, price: 134 };

describe('F02 TradeFormComponent', () => {
  let fixture: ComponentFixture<TradeFormComponent>;
  let component: TradeFormComponent;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TradeFormComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TradeFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const submitButton = () => byTestId(fixture, 'submit') as HTMLButtonElement;

  function fillValid(): void {
    component.form.setValue({ ...VALID });
    fixture.detectChanges();
  }

  describe('visible', () => {
    it('F02_submitIsDisabledWhileInvalidAndEnabledWhenValid', () => {
      expect(submitButton().disabled).toBe(true);

      fillValid();
      expect(submitButton().disabled).toBe(false);

      component.form.controls.shares.setValue(0);
      fixture.detectChanges();
      expect(submitButton().disabled).toBe(true);
    });

    it('F02_shouldPostAndEmitCreatedOn201', () => {
      const emitted: Trade[] = [];
      component.created.subscribe((t) => emitted.push(t));

      fillValid();
      submitButton().click();

      const req = http.expectOne('/trades');
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(expect.objectContaining(VALID));
      req.flush(TRADES[0], { status: 201, statusText: 'Created' });
      fixture.detectChanges();

      expect(emitted).toEqual([TRADES[0]]);
    });
  });

  describe('hidden', () => {
    const invalidCases: [string, Partial<typeof VALID> | Record<string, unknown>][] = [
      ['type', { type: 'hold' }],
      ['type', { type: '' }],
      ['user_id', { user_id: null }],
      ['symbol', { symbol: '' }],
      ['symbol', { symbol: '   ' }],
      ['shares', { shares: 0 }],
      ['shares', { shares: 101 }],
      ['shares', { shares: null }],
      ['price', { price: 0 }],
      ['price', { price: -1 }],
    ];

    it.each(invalidCases)('F02_showsErrorFor_%s_onlyWhenInvalidAndTouched (%o)', (field, patch) => {
      component.form.setValue({ ...VALID, ...patch } as typeof VALID);
      fixture.detectChanges();
      expect(byTestId(fixture, `error-${field}`)).toBeNull(); // inválido, mas não tocado

      component.form.get(field)!.markAsTouched();
      fixture.detectChanges();
      expect(byTestId(fixture, `error-${field}`)).not.toBeNull();
    });

    it('F02_validTouchedFieldsShowNoErrors', () => {
      fillValid();
      component.form.markAllAsTouched();
      fixture.detectChanges();

      for (const field of Object.keys(VALID)) {
        expect(byTestId(fixture, `error-${field}`)).toBeNull();
      }
    });

    it('F02_doesNotPostWhileInvalid', () => {
      expect(submitButton().disabled).toBe(true);
      submitButton().click();
      http.expectNone('/trades');
    });

    it('F02_clearsFormAfter201', () => {
      fillValid();
      submitButton().click();
      http.expectOne('/trades').flush(TRADES[0], { status: 201, statusText: 'Created' });
      fixture.detectChanges();

      const value = component.form.getRawValue();
      expect([value.symbol, value.user_id, value.shares, value.price]).toEqual([
        expect.toSatisfy((v: unknown) => v === '' || v === null),
        null,
        null,
        null,
      ]);
      expect(component.form.pristine).toBe(true);
    });

    it('F02_showsBackendMessagesOn400', () => {
      const emitted: Trade[] = [];
      component.created.subscribe((t) => emitted.push(t));

      fillValid();
      submitButton().click();
      http
        .expectOne('/trades')
        .flush(
          { errors: { symbol: 'symbol is not listed', shares: 'shares limit exceeded' } },
          { status: 400, statusText: 'Bad Request' },
        );
      fixture.detectChanges();

      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain('symbol is not listed');
      expect(text).toContain('shares limit exceeded');
      expect(emitted).toEqual([]);
    });
  });
});
