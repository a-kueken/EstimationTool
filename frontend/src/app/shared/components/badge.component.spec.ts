import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { getStatusColor } from './badge.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 1 (Badge-Teil): Design-System-Komponenten-Stil-Mapping', () => {
  const STATUS_COLOR_MAP: Record<string, string> = {
    'Neu': '#78909C',
    'Offen': '#78909C',
    'In Schätzung': '#FFA000',
    'In Bearbeitung': '#FFA000',
    'Geschätzt': '#1CB4C6',
    'Abgeschlossen': '#B2D34A',
  };

  /**
   * **Validates: Requirements 2.1**
   *
   * Für jede gültige Status-Zeichenkette soll die Badge-Komponente
   * die korrekte Farbe gemäß STATUS_META zurückgeben.
   */
  it('gibt für jeden gültigen Status die korrekte Farbe zurück', () => {
    const validStatusArb = fc.constantFrom(
      'Neu',
      'In Schätzung',
      'Geschätzt',
      'Abgeschlossen',
      'Offen',
      'In Bearbeitung',
    );

    fc.assert(
      fc.property(validStatusArb, (status) => {
        const result = getStatusColor(status);
        expect(result).toBe(STATUS_COLOR_MAP[status]);
      }),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.1**
   *
   * Für unbekannte Status-Zeichenketten soll die Fallback-Farbe #78909C
   * zurückgegeben werden.
   */
  it('gibt für unbekannte Status die Fallback-Farbe #78909C zurück', () => {
    const knownStatuses = new Set(Object.keys(STATUS_COLOR_MAP));

    fc.assert(
      fc.property(
        fc.string().filter((s) => !knownStatuses.has(s)),
        (unknownStatus) => {
          expect(getStatusColor(unknownStatus)).toBe('#78909C');
        },
      ),
      { numRuns: 100 },
    );
  });
});
