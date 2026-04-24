import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import {
  berechneMinMaxMittel,
  berechneKonsolidierungsSummen,
} from './konsolidierung.utils';

// ═══════════════════════════════════════════════════════════════════════
// Property 11: Min/Ø/Max-Berechnung
// ═══════════════════════════════════════════════════════════════════════

/**
 * @allure.suite Consolidation View
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 11: Min/Ø/Max-Berechnung', () => {
  /**
   * **Validates: Requirements 8.3**
   *
   * Für jedes nicht-leere Array von Schätzer-PT-Werten soll Min gleich dem Minimum,
   * Ø gleich dem arithmetischen Mittel (gerundet auf 1 Dezimalstelle),
   * und Max gleich dem Maximum sein.
   */
  it('Min = Minimum, Ø = arithmetisches Mittel (1 Dezimalstelle), Max = Maximum', () => {
    fc.assert(
      fc.property(
        fc.array(fc.double({ min: 0, max: 10000, noNaN: true, noDefaultInfinity: true }), {
          minLength: 1,
          maxLength: 50,
        }),
        (werte: number[]) => {
          const result = berechneMinMaxMittel(werte);

          const expectedMin = Math.min(...werte);
          const expectedMax = Math.max(...werte);
          const expectedSum = werte.reduce((acc, v) => acc + v, 0);
          const expectedMittel = Math.round((expectedSum / werte.length) * 10) / 10;

          expect(result.min).toBe(expectedMin);
          expect(result.max).toBe(expectedMax);
          expect(result.mittel).toBe(expectedMittel);
        },
      ),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 8.3**
   *
   * Min ≤ Ø ≤ Max muss immer gelten.
   */
  it('Min ≤ Ø ≤ Max für alle nicht-leeren Arrays', () => {
    // Use integer-based values (step 0.5) to avoid floating-point subnormal issues
    const ptWertArb = fc.integer({ min: 0, max: 2000 }).map(n => n / 2);

    fc.assert(
      fc.property(
        fc.array(ptWertArb, { minLength: 1, maxLength: 50 }),
        (werte: number[]) => {
          const result = berechneMinMaxMittel(werte);
          expect(result.min).toBeLessThanOrEqual(result.mittel);
          expect(result.mittel).toBeLessThanOrEqual(result.max);
        },
      ),
      { numRuns: 100 },
    );
  });
});


// ═══════════════════════════════════════════════════════════════════════
// Property 12: Konsolidierungs-Summen
// ═══════════════════════════════════════════════════════════════════════

/**
 * @allure.suite Consolidation View
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 12: Konsolidierungs-Summen', () => {
  /**
   * **Validates: Requirements 8.7**
   *
   * Für jede beliebige Menge von finalen PT-Werten soll die Gruppengesamt-Summe
   * gleich der Summe der finalen Werte innerhalb der Gruppe sein,
   * und die Gesamtsumme gleich der Summe aller Gruppengesamt-Summen.
   */
  it('Gruppensumme = Summe der finalen Werte in der Gruppe, Gesamt = Summe aller Gruppensummen', () => {
    const anforderungIdArb = fc.uuid();

    const gruppeArb = fc.record({
      anforderungIds: fc.array(anforderungIdArb, { minLength: 0, maxLength: 10 }),
    });

    const gruppenArb = fc.array(gruppeArb, { minLength: 0, maxLength: 5 });

    fc.assert(
      fc.property(gruppenArb, (gruppen) => {
        // Build finaleWerte with random values for all anforderung ids
        const finaleWerte: Record<string, number> = {};
        for (const gruppe of gruppen) {
          for (const id of gruppe.anforderungIds) {
            finaleWerte[id] = Math.round(Math.random() * 200) / 2; // step 0.5
          }
        }

        const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);

        // Verify each group sum
        for (let i = 0; i < gruppen.length; i++) {
          const expectedGruppenSumme = gruppen[i].anforderungIds.reduce(
            (sum, id) => sum + (finaleWerte[id] ?? 0),
            0,
          );
          expect(result.gruppenSummen[String(i)]).toBe(expectedGruppenSumme);
        }

        // Verify total = sum of all group sums
        const expectedGesamt = Object.values(result.gruppenSummen).reduce(
          (sum, val) => sum + val,
          0,
        );
        expect(result.gesamt).toBe(expectedGesamt);
      }),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 8.7**
   *
   * Wenn alle finalen Werte 0 sind, sollen alle Gruppensummen und die Gesamtsumme 0 sein.
   */
  it('alle Summen sind 0 wenn alle finalen Werte 0', () => {
    fc.assert(
      fc.property(
        fc.array(
          fc.record({
            anforderungIds: fc.array(fc.uuid(), { minLength: 1, maxLength: 8 }),
          }),
          { minLength: 1, maxLength: 5 },
        ),
        (gruppen) => {
          const finaleWerte: Record<string, number> = {};
          for (const g of gruppen) {
            for (const id of g.anforderungIds) {
              finaleWerte[id] = 0;
            }
          }

          const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);

          for (let i = 0; i < gruppen.length; i++) {
            expect(result.gruppenSummen[String(i)]).toBe(0);
          }
          expect(result.gesamt).toBe(0);
        },
      ),
      { numRuns: 100 },
    );
  });
});

// ═══════════════════════════════════════════════════════════════════════
// Unit Tests für Consolidation-View
// ═══════════════════════════════════════════════════════════════════════

/**
 * @allure.suite Consolidation View
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('berechneMinMaxMittel – Unit Tests', () => {
  /**
   * **Validates: Requirements 8.3**
   */
  it('gibt { min: 0, mittel: 0, max: 0 } für leeres Array zurück', () => {
    const result = berechneMinMaxMittel([]);
    expect(result).toEqual({ min: 0, mittel: 0, max: 0 });
  });

  it('berechnet korrekt für ein einzelnes Element', () => {
    const result = berechneMinMaxMittel([5]);
    expect(result).toEqual({ min: 5, mittel: 5, max: 5 });
  });

  it('berechnet korrekt für mehrere Elemente', () => {
    const result = berechneMinMaxMittel([2, 4, 6]);
    expect(result.min).toBe(2);
    expect(result.max).toBe(6);
    expect(result.mittel).toBe(4);
  });

  it('rundet Mittelwert auf 1 Dezimalstelle', () => {
    // 1 + 2 + 3 = 6, 6/3 = 2.0
    expect(berechneMinMaxMittel([1, 2, 3]).mittel).toBe(2);
    // 1 + 2 = 3, 3/2 = 1.5
    expect(berechneMinMaxMittel([1, 2]).mittel).toBe(1.5);
    // 1 + 1 + 2 = 4, 4/3 = 1.333... → 1.3
    expect(berechneMinMaxMittel([1, 1, 2]).mittel).toBe(1.3);
    // 1 + 2 + 3 + 4 + 5 + 6 = 21, 21/6 = 3.5
    expect(berechneMinMaxMittel([1, 2, 3, 4, 5, 6]).mittel).toBe(3.5);
  });

  it('behandelt identische Werte korrekt', () => {
    const result = berechneMinMaxMittel([3, 3, 3]);
    expect(result).toEqual({ min: 3, mittel: 3, max: 3 });
  });

  it('behandelt Dezimalwerte korrekt', () => {
    const result = berechneMinMaxMittel([0.5, 1.5, 2.5]);
    expect(result.min).toBe(0.5);
    expect(result.max).toBe(2.5);
    expect(result.mittel).toBe(1.5);
  });
});

/**
 * @allure.suite Consolidation View
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('berechneKonsolidierungsSummen – Unit Tests', () => {
  /**
   * **Validates: Requirements 8.7**
   */
  it('gibt leere Summen zurück bei leeren Gruppen', () => {
    const result = berechneKonsolidierungsSummen([], {});
    expect(result.gruppenSummen).toEqual({});
    expect(result.gesamt).toBe(0);
  });

  it('berechnet korrekt bei einer Gruppe', () => {
    const gruppen = [{ anforderungIds: ['a1', 'a2', 'a3'] }];
    const finaleWerte = { a1: 5, a2: 3.5, a3: 1.5 };

    const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);
    expect(result.gruppenSummen['0']).toBe(10);
    expect(result.gesamt).toBe(10);
  });

  it('behandelt fehlende Werte als 0', () => {
    const gruppen = [{ anforderungIds: ['a1', 'a2'] }];
    const finaleWerte = { a1: 7 }; // a2 missing

    const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);
    expect(result.gruppenSummen['0']).toBe(7);
    expect(result.gesamt).toBe(7);
  });

  it('berechnet korrekt über mehrere Gruppen', () => {
    const gruppen = [
      { anforderungIds: ['a1', 'a2'] },
      { anforderungIds: ['a3'] },
      { anforderungIds: ['a4', 'a5', 'a6'] },
    ];
    const finaleWerte = { a1: 2, a2: 3, a3: 5, a4: 1, a5: 0, a6: 4 };

    const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);
    expect(result.gruppenSummen['0']).toBe(5);
    expect(result.gruppenSummen['1']).toBe(5);
    expect(result.gruppenSummen['2']).toBe(5);
    expect(result.gesamt).toBe(15);
  });

  it('berechnet korrekt bei Gruppe ohne Anforderungen', () => {
    const gruppen = [
      { anforderungIds: [] },
      { anforderungIds: ['a1'] },
    ];
    const finaleWerte = { a1: 10 };

    const result = berechneKonsolidierungsSummen(gruppen, finaleWerte);
    expect(result.gruppenSummen['0']).toBe(0);
    expect(result.gruppenSummen['1']).toBe(10);
    expect(result.gesamt).toBe(10);
  });
});
