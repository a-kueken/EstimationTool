import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { berechnePTSummen, GruppeInput } from './schaetzer-ansicht.utils';

/**
 * @allure.suite Estimator View
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 10: PT-Summenberechnung', () => {
  /**
   * **Validates: Requirements 7.4, 7.6**
   *
   * Für jede beliebige Menge von PT-Werten über Anforderungen und Gruppen hinweg
   * soll die Gruppensumme gleich der Summe aller PT-Werte innerhalb der Gruppe sein,
   * und der Gesamtaufwand soll gleich der Summe aller Gruppensummen sein.
   */
  it('Gruppensumme = Summe aller PT-Werte in der Gruppe, Gesamt = Summe aller Gruppensummen', () => {
    // Generator: array of groups, each with a unique id and array of requirements with unique ids
    const anforderungArb = fc.record({
      id: fc.uuid(),
    });

    const gruppeArb = fc.record({
      id: fc.uuid(),
      anforderungen: fc.array(anforderungArb, { minLength: 0, maxLength: 10 }),
    });

    const gruppenArb = fc.array(gruppeArb, { minLength: 0, maxLength: 5 });

    fc.assert(
      fc.property(gruppenArb, (gruppen: GruppeInput[]) => {
        // Collect all anforderung ids
        const alleAnfIds = gruppen.flatMap(g => g.anforderungen.map(a => a.id));

        // Generate random PT values (including null) for each anforderung
        const werte: Record<string, number | null> = {};
        for (const id of alleAnfIds) {
          // Use a simple deterministic approach: assign a value based on id hash
          const rand = Math.random();
          werte[id] = rand < 0.2 ? null : Math.round(rand * 100 * 2) / 2; // step 0.5
        }

        const result = berechnePTSummen(gruppen, werte);

        // Verify each group sum
        for (const gruppe of gruppen) {
          const expectedGruppenSumme = gruppe.anforderungen.reduce(
            (sum, anf) => sum + (werte[anf.id] ?? 0),
            0,
          );
          expect(result.gruppenSummen[gruppe.id]).toBe(expectedGruppenSumme);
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
   * **Validates: Requirements 7.4, 7.6**
   *
   * Wenn alle Werte null sind, sollen alle Gruppensummen und der Gesamtaufwand 0 sein.
   */
  it('alle Gruppensummen und Gesamt sind 0 wenn alle Werte null', () => {
    fc.assert(
      fc.property(
        fc.array(
          fc.record({
            id: fc.uuid(),
            anforderungen: fc.array(fc.record({ id: fc.uuid() }), { minLength: 1, maxLength: 8 }),
          }),
          { minLength: 1, maxLength: 5 },
        ),
        (gruppen: GruppeInput[]) => {
          const werte: Record<string, number | null> = {};
          for (const g of gruppen) {
            for (const a of g.anforderungen) {
              werte[a.id] = null;
            }
          }

          const result = berechnePTSummen(gruppen, werte);

          for (const gruppe of gruppen) {
            expect(result.gruppenSummen[gruppe.id]).toBe(0);
          }
          expect(result.gesamt).toBe(0);
        },
      ),
      { numRuns: 100 },
    );
  });
});

/**
 * @allure.suite Estimator View
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('berechnePTSummen – Unit Tests', () => {
  /**
   * **Validates: Requirements 7.4, 7.6**
   */
  it('gibt leere Summen zurück bei leeren Gruppen', () => {
    const result = berechnePTSummen([], {});
    expect(result.gruppenSummen).toEqual({});
    expect(result.gesamt).toBe(0);
  });

  it('berechnet korrekt bei einer Gruppe mit allen Werten gefüllt', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }, { id: 'a3' }] },
    ];
    const werte: Record<string, number | null> = {
      a1: 5,
      a2: 3.5,
      a3: 1.5,
    };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(10);
    expect(result.gesamt).toBe(10);
  });

  it('behandelt null-Werte als 0', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }] },
    ];
    const werte: Record<string, number | null> = {
      a1: 4,
      a2: null,
    };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(4);
    expect(result.gesamt).toBe(4);
  });

  it('behandelt fehlende Werte als 0', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }] },
    ];
    // a2 is not in werte at all
    const werte: Record<string, number | null> = { a1: 7 };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(7);
    expect(result.gesamt).toBe(7);
  });

  it('berechnet korrekt über mehrere Gruppen', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }] },
      { id: 'g2', anforderungen: [{ id: 'a3' }] },
      { id: 'g3', anforderungen: [{ id: 'a4' }, { id: 'a5' }, { id: 'a6' }] },
    ];
    const werte: Record<string, number | null> = {
      a1: 2,
      a2: 3,
      a3: 5,
      a4: 1,
      a5: null,
      a6: 4,
    };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(5);
    expect(result.gruppenSummen['g2']).toBe(5);
    expect(result.gruppenSummen['g3']).toBe(5);
    expect(result.gesamt).toBe(15);
  });

  it('berechnet korrekt bei Gruppe ohne Anforderungen', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [] },
      { id: 'g2', anforderungen: [{ id: 'a1' }] },
    ];
    const werte: Record<string, number | null> = { a1: 10 };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(0);
    expect(result.gruppenSummen['g2']).toBe(10);
    expect(result.gesamt).toBe(10);
  });
});
