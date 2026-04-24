import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { renderBreadcrumbs } from './topbar.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 3: Topbar Breadcrumb-Rendering', () => {
  const breadcrumbArb = fc.record({
    label: fc.string({ minLength: 1, maxLength: 50 }),
    route: fc.option(fc.array(fc.string({ minLength: 1, maxLength: 20 }), { minLength: 1, maxLength: 3 }), { nil: undefined }),
  });

  /**
   * **Validates: Requirements 2.7**
   *
   * Für jedes beliebige Array von Breadcrumb-Elementen soll die Topbar
   * jedes Label in der korrekten Reihenfolge rendern, wobei Elemente mit
   * Route klickbar sind und das letzte Element nicht klickbar ist.
   */
  it('gibt die gleiche Anzahl von Elementen zurück wie die Eingabe', () => {
    fc.assert(
      fc.property(
        fc.array(breadcrumbArb, { minLength: 0, maxLength: 10 }),
        (breadcrumbs) => {
          const result = renderBreadcrumbs(breadcrumbs);
          expect(result.length).toBe(breadcrumbs.length);
        },
      ),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.7**
   *
   * Labels werden in der gleichen Reihenfolge wie die Eingabe zurückgegeben.
   */
  it('behält die Reihenfolge der Labels bei', () => {
    fc.assert(
      fc.property(
        fc.array(breadcrumbArb, { minLength: 1, maxLength: 10 }),
        (breadcrumbs) => {
          const result = renderBreadcrumbs(breadcrumbs);
          for (let i = 0; i < breadcrumbs.length; i++) {
            expect(result[i].label).toBe(breadcrumbs[i].label);
          }
        },
      ),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.7**
   *
   * Elemente mit Route sind klickbar, außer das letzte Element.
   * Das letzte Element ist niemals klickbar.
   */
  it('Elemente mit Route sind klickbar (außer das letzte), letztes Element ist nie klickbar', () => {
    fc.assert(
      fc.property(
        fc.array(breadcrumbArb, { minLength: 1, maxLength: 10 }),
        (breadcrumbs) => {
          const result = renderBreadcrumbs(breadcrumbs);
          const lastIndex = result.length - 1;

          for (let i = 0; i < result.length; i++) {
            if (i === lastIndex) {
              // Last item is never clickable
              expect(result[i].clickable).toBe(false);
            } else {
              // Non-last items are clickable only if they have a route
              const hasRoute = breadcrumbs[i].route !== undefined && breadcrumbs[i].route !== null;
              expect(result[i].clickable).toBe(hasRoute);
            }
          }
        },
      ),
      { numRuns: 100 },
    );
  });
});
