import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { getButtonStyles } from './button.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 1 (Button-Teil): Design-System-Komponenten-Stil-Mapping', () => {
  const VARIANT_EXPECTED: Record<string, { bg: string; color: string; border: string }> = {
    primary:   { bg: '#FF682D', color: '#FFFFFF', border: 'none' },
    secondary: { bg: 'transparent', color: '#B0BEC5', border: '1px solid var(--color-border)' },
    ghost:     { bg: 'transparent', color: '#B0BEC5', border: 'none' },
    danger:    { bg: '#FF232F', color: '#FFFFFF', border: 'none' },
    teal:      { bg: '#1CB4C6', color: '#FFFFFF', border: 'none' },
    lime:      { bg: '#B2D34A', color: '#000000', border: 'none' },
    amber:     { bg: '#FFA000', color: '#000000', border: 'none' },
  };

  /**
   * **Validates: Requirements 2.2**
   *
   * Für jede gültige Button-Variante sollen die korrekten Hintergrund-,
   * Text- und Border-Eigenschaften angewendet werden.
   */
  it('gibt für jede gültige Variante die korrekten Styles zurück', () => {
    const validVariantArb = fc.constantFrom(
      'primary',
      'secondary',
      'ghost',
      'danger',
      'teal',
      'lime',
      'amber',
    );

    fc.assert(
      fc.property(validVariantArb, (variant) => {
        const result = getButtonStyles(variant);
        const expected = VARIANT_EXPECTED[variant];
        expect(result.bg).toBe(expected.bg);
        expect(result.color).toBe(expected.color);
        expect(result.border).toBe(expected.border);
      }),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.2**
   *
   * Für unbekannte Varianten soll auf die Primary-Styles zurückgefallen werden.
   */
  it('fällt bei unbekannten Varianten auf Primary-Styles zurück', () => {
    const knownVariants = new Set(Object.keys(VARIANT_EXPECTED));

    fc.assert(
      fc.property(
        fc.string().filter((s) => !knownVariants.has(s)),
        (unknownVariant) => {
          const result = getButtonStyles(unknownVariant);
          expect(result.bg).toBe('#FF682D');
          expect(result.color).toBe('#FFFFFF');
          expect(result.border).toBe('none');
        },
      ),
      { numRuns: 100 },
    );
  });
});
