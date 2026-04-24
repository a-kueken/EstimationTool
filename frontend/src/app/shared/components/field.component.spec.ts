import { describe, it, expect } from 'vitest';
import { formatFieldLabel } from './field.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('FieldComponent – formatFieldLabel', () => {
  it('wandelt das Label in Großbuchstaben um', () => {
    expect(formatFieldLabel('email', false)).toBe('EMAIL');
    expect(formatFieldLabel('Projektname', false)).toBe('PROJEKTNAME');
  });

  it('hängt ein Sternchen an wenn required=true', () => {
    expect(formatFieldLabel('email', true)).toBe('EMAIL *');
    expect(formatFieldLabel('Passwort', true)).toBe('PASSWORT *');
  });

  it('hängt kein Sternchen an wenn required=false', () => {
    expect(formatFieldLabel('email', false)).toBe('EMAIL');
    expect(formatFieldLabel('Beschreibung', false)).toBe('BESCHREIBUNG');
  });

  it('behandelt leere Labels korrekt', () => {
    expect(formatFieldLabel('', false)).toBe('');
    expect(formatFieldLabel('', true)).toBe(' *');
  });
});

import fc from 'fast-check';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 2: Field-Komponente Label-Rendering', () => {
  /**
   * **Validates: Requirements 2.4**
   *
   * Für jede beliebige Label-Zeichenkette und jeden Wert des Required-Flags
   * soll die Field-Komponente das Label in Großbuchstaben rendern und den
   * Required-Indikator (*) genau dann anzeigen, wenn required=true ist.
   */
  it('rendert Label in Großbuchstaben und zeigt Required-Indikator korrekt an', () => {
    fc.assert(
      fc.property(fc.string(), fc.boolean(), (label, required) => {
        const result = formatFieldLabel(label, required);

        // Result always starts with the uppercased label
        expect(result.startsWith(label.toUpperCase())).toBe(true);

        if (required) {
          // Ends with ' *' when required
          expect(result).toBe(`${label.toUpperCase()} *`);
        } else {
          // Equals exactly the uppercased label when not required
          expect(result).toBe(label.toUpperCase());
        }
      }),
      { numRuns: 100 },
    );
  });
});
