import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { allByTestId, byTestId, TRADES } from '../testing';
import { TradesPageComponent } from './trades-page';

describe('F04 TradesPageComponent', () => {
  let fixture: ComponentFixture<TradesPageComponent>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TradesPageComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TradesPageComponent);
    fixture.detectChanges();
    http.expectOne('/trades').flush(TRADES);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function clickItem(index: number): void {
    allByTestId(fixture, 'trade-item')[index].click();
    fixture.detectChanges();
  }

  describe('visible', () => {
    it('F04_clickingItemShowsDetail', () => {
      expect(byTestId(fixture, 'trade-detail')).toBeNull();

      clickItem(1);

      expect(byTestId(fixture, 'trade-detail')?.textContent).toContain('XYZ');
    });
  });

  describe('hidden', () => {
    it('F04_closeHidesDetail', () => {
      clickItem(0);
      (byTestId(fixture, 'close') as HTMLButtonElement).click();
      fixture.detectChanges();

      expect(byTestId(fixture, 'trade-detail')).toBeNull();
    });

    it('F04_clickingAnotherItemSwapsDetail', () => {
      clickItem(0);
      clickItem(2);

      expect(allByTestId(fixture, 'trade-detail').length).toBe(1);
      expect(byTestId(fixture, 'trade-detail')?.textContent).toContain('ABC');
    });
  });
});
