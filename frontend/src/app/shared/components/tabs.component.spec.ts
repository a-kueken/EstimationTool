import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import { isActiveTab } from './tabs.component';

/**
 * @allure.suite Shared Components
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Property 4: Tabs Active-Indicator', () => {
  /**
   * **Validates: Requirements 2.9**
   *
   * Für jedes Array von Tab-Definitionen und jede gültige Active-Tab-ID
   * soll genau ein Tab den aktiven Indikator haben.
   */
  it('genau ein Tab hat den aktiven Indikator für jede gültige Active-Tab-ID', () => {
    const tabDefArb = fc.record({
      id: fc.string({ minLength: 1, maxLength: 20 }),
      label: fc.string({ minLength: 1, maxLength: 50 }),
    });

    const tabsWithActiveArb = fc
      .array(tabDefArb, { minLength: 1, maxLength: 20 })
      .chain((tabs) => {
        // Ensure unique IDs
        const uniqueTabs = tabs.filter(
          (tab, idx, arr) => arr.findIndex((t) => t.id === tab.id) === idx,
        );
        if (uniqueTabs.length === 0) {
          return fc.constant({ tabs: [{ id: 'default', label: 'Default' }], activeId: 'default' });
        }
        return fc.constantFrom(...uniqueTabs.map((t) => t.id)).map((activeId) => ({
          tabs: uniqueTabs,
          activeId,
        }));
      });

    fc.assert(
      fc.property(tabsWithActiveArb, ({ tabs, activeId }) => {
        const activeCount = tabs.filter((tab) => isActiveTab(tab.id, activeId)).length;
        expect(activeCount).toBe(1);
      }),
      { numRuns: 100 },
    );
  });

  /**
   * **Validates: Requirements 2.9**
   *
   * Der aktive Tab soll mit der übergebenen Active-Tab-ID übereinstimmen.
   */
  it('der aktive Tab stimmt mit der Active-Tab-ID überein', () => {
    const tabDefArb = fc.record({
      id: fc.string({ minLength: 1, maxLength: 20 }),
      label: fc.string({ minLength: 1, maxLength: 50 }),
    });

    const tabsWithActiveArb = fc
      .array(tabDefArb, { minLength: 1, maxLength: 20 })
      .chain((tabs) => {
        const uniqueTabs = tabs.filter(
          (tab, idx, arr) => arr.findIndex((t) => t.id === tab.id) === idx,
        );
        if (uniqueTabs.length === 0) {
          return fc.constant({ tabs: [{ id: 'default', label: 'Default' }], activeId: 'default' });
        }
        return fc.constantFrom(...uniqueTabs.map((t) => t.id)).map((activeId) => ({
          tabs: uniqueTabs,
          activeId,
        }));
      });

    fc.assert(
      fc.property(tabsWithActiveArb, ({ tabs, activeId }) => {
        for (const tab of tabs) {
          if (tab.id === activeId) {
            expect(isActiveTab(tab.id, activeId)).toBe(true);
          } else {
            expect(isActiveTab(tab.id, activeId)).toBe(false);
          }
        }
      }),
      { numRuns: 100 },
    );
  });
});
