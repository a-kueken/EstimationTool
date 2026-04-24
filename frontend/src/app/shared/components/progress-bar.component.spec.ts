import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { berechneProgressBar } from './progress-bar.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 5: ProgressBar Berechnung', () => {
  /**
   * **Validates: Requirements 2.10**
   *
   * Für alle Werte value und total mit 0 ≤ value ≤ total soll der Prozentsatz
   * gleich round(value/total*100) sein (0 wenn total=0), und die Farbe soll
   * lime bei 100%, amber bei teilweise und tertiary bei 0% sein.
   */
  it('berechnet Prozentsatz und Farbe korrekt für alle gültigen Werte', () => {
    fc.assert(
      fc.property(
        fc.nat(1000),
        fc.nat(1000),
        (rawValue, total) => {
          const value = Math.min(rawValue, total);
          const expectedPct = total > 0 ? Math.round((value / total) * 100) : 0;

          let expectedColor: string;
          if (expectedPct === 100) {
            expectedColor = '#B2D34A'; // lime
          } else if (expectedPct > 0) {
            expectedColor = '#FFA000'; // amber
          } else {
            expectedColor = '#78909C'; // tertiary
          }

          const result = berechneProgressBar(value, total);
          expect(result.pct).toBe(expectedPct);
          expect(result.color).toBe(expectedColor);
        },
      ),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.10**
   *
   * Wenn total=0, soll der Prozentsatz 0 und die Farbe tertiary sein.
   */
  it('gibt 0% und tertiary-Farbe zurück wenn total=0', () => {
    fc.assert(
      fc.property(fc.nat(1000), (value) => {
        const result = berechneProgressBar(value, 0);
        expect(result.pct).toBe(0);
        expect(result.color).toBe('#78909C');
      }),
      { numRuns: 100 },
    );
  });
});
