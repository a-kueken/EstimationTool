import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { getBannerMeta } from './banner.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 1 (Banner-Teil): Design-System-Komponenten-Stil-Mapping', () => {
  const EXPECTED_META: Record<string, { icon: string; color: string }> = {
    info:    { icon: 'ℹ️', color: '#1CB4C6' },
    warn:    { icon: '⚠️', color: '#FFA000' },
    success: { icon: '✅', color: '#B2D34A' },
    error:   { icon: '❌', color: '#FF232F' },
  };

  /**
   * **Validates: Requirements 2.11**
   *
   * Für jeden gültigen Banner-Typ sollen das korrekte Icon und
   * Farbschema angewendet werden.
   */
  it('gibt für jeden gültigen Banner-Typ das korrekte Icon und Farbschema zurück', () => {
    const validTypeArb = fc.constantFrom('info', 'warn', 'success', 'error');

    fc.assert(
      fc.property(validTypeArb, (type) => {
        const result = getBannerMeta(type);
        expect(result.icon).toBe(EXPECTED_META[type].icon);
        expect(result.color).toBe(EXPECTED_META[type].color);
      }),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.11**
   *
   * Für unbekannte Banner-Typen soll der Fallback auf 'info' erfolgen.
   */
  it('gibt für unbekannte Typen den info-Fallback zurück', () => {
    const knownTypes = new Set(['info', 'warn', 'success', 'error']);

    fc.assert(
      fc.property(
        fc.string().filter((s) => !knownTypes.has(s)),
        (unknownType) => {
          const result = getBannerMeta(unknownType);
          expect(result).toEqual(EXPECTED_META['info']);
        },
      ),
      { numRuns: 100 },
    );
  });
});
