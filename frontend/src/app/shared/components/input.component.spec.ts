import { describe, it, expect } from 'vitest';
import { parseNumericValue } from './numeric-input.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 *
 * Unit tests for Input, Textarea, and NumericInput components.
 * Component rendering tests are deferred to integration/screen tests
 * due to Vitest + Angular JIT compilation limitations with standalone components.
 *
 * Validates: Requirements 2.3
 */
describe('parseNumericValue (NumericInputComponent)', () => {
  it('should parse valid decimal numbers', () => {
    expect(parseNumericValue('3.5')).toBe(3.5);
    expect(parseNumericValue('0.5')).toBe(0.5);
    expect(parseNumericValue('100')).toBe(100);
  });

  it('should parse zero', () => {
    expect(parseNumericValue('0')).toBe(0);
  });

  it('should return 0 for empty string', () => {
    expect(parseNumericValue('')).toBe(0);
  });

  it('should return 0 for non-numeric strings', () => {
    expect(parseNumericValue('abc')).toBe(0);
    expect(parseNumericValue('not-a-number')).toBe(0);
  });

  it('should parse negative numbers', () => {
    expect(parseNumericValue('-1.5')).toBe(-1.5);
  });

  it('should parse strings with leading numbers', () => {
    expect(parseNumericValue('3.5abc')).toBe(3.5);
  });
});
