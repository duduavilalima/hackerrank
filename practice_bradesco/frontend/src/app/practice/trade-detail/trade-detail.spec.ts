import { ComponentFixture, TestBed } from '@angular/core/testing';

import { byTestId, TRADES } from '../testing';
import { TradeDetailComponent } from './trade-detail';

describe('F04 TradeDetailComponent', () => {
  let fixture: ComponentFixture<TradeDetailComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [TradeDetailComponent] });
    fixture = TestBed.createComponent(TradeDetailComponent);
    fixture.componentRef.setInput('trade', TRADES[0]);
    fixture.detectChanges();
  });

  const detailText = () => byTestId(fixture, 'trade-detail')?.textContent ?? '';

  describe('visible', () => {
    it('F04_shouldRenderTradeFromInput', () => {
      const text = detailText();
      expect(text).toContain('ABX');
      expect(text).toContain('buy');
      expect(text).toContain('30');
      expect(text).toContain('134');
      expect(text).toContain('23');
    });

    it('F04_shouldEmitCloseOnClick', () => {
      let closed = 0;
      fixture.componentInstance.close.subscribe(() => closed++);

      (byTestId(fixture, 'close') as HTMLButtonElement).click();

      expect(closed).toBe(1);
    });
  });

  describe('hidden', () => {
    it('F04_shouldReRenderWhenInputChanges', () => {
      fixture.componentRef.setInput('trade', TRADES[1]);
      fixture.detectChanges();

      expect(detailText()).toContain('XYZ');
      expect(detailText()).not.toContain('ABX');
    });
  });
});
