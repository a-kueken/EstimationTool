import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import {
  sortByStatusPriority,
  getStatusLabel,
  getStatusColor,
} from './schaetzanforderungen.utils';

/**
 * @allure.suite Project-Detail-Screen – Schätzanforderungen
 * @allure.feature ui-redesign
 * @allure.severity critical
 *
 * Property-based and unit tests for the Project Detail screen.
 * Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6
 */

// ── Status constants ─────────────────────────────────────────────────

const ALL_STATUSES = ['IN_SCHAETZUNG', 'GESCHAETZT', 'NEU', 'ABGESCHLOSSEN'] as const;

const STATUS_PRIORITY: Record<string, number> = {
  IN_SCHAETZUNG: 0,
  GESCHAETZT: 1,
  NEU: 2,
  ABGESCHLOSSEN: 3,
};

// ── Arbitrary generators ─────────────────────────────────────────────

const statusArb = fc.constantFrom(...ALL_STATUSES);

const saItemArb = fc.record({
  status: statusArb,
  id: fc.uuid(),
  bezeichnung: fc.string({ minLength: 1, maxLength: 50 }),
});

// ─── Property 7: SA-Listen-Sortierung nach Status-Priorität ─────────
// **Validates: Requirements 5.3**

describe('Property 7: SA-Listen-Sortierung nach Status-Priorität', () => {
  it('soll die Prioritätsreihenfolge einhalten: In Schätzung (0) > Geschätzt (1) > Neu (2) > Abgeschlossen (3)', () => {
    fc.assert(
      fc.property(fc.array(saItemArb, { minLength: 0, maxLength: 50 }), (items) => {
        const sorted = sortByStatusPriority(items);

        // Length must be preserved
        expect(sorted.length).toBe(items.length);

        // Verify ordering: each consecutive pair must have non-decreasing priority
        for (let i = 1; i < sorted.length; i++) {
          const prevPriority = STATUS_PRIORITY[sorted[i - 1].status] ?? 99;
          const currPriority = STATUS_PRIORITY[sorted[i].status] ?? 99;
          expect(prevPriority).toBeLessThanOrEqual(currPriority);
        }
      }),
      { numRuns: 100 },
    );
  });

  it('soll alle Elemente beibehalten (keine Elemente verlieren oder hinzufügen)', () => {
    fc.assert(
      fc.property(fc.array(saItemArb, { minLength: 0, maxLength: 50 }), (items) => {
        const sorted = sortByStatusPriority(items);

        // Same length
        expect(sorted.length).toBe(items.length);

        // Same elements (by id)
        const originalIds = items.map(i => i.id).sort();
        const sortedIds = sorted.map(i => i.id).sort();
        expect(sortedIds).toEqual(originalIds);
      }),
      { numRuns: 100 },
    );
  });

  it('soll idempotent sein (doppeltes Sortieren ändert nichts)', () => {
    fc.assert(
      fc.property(fc.array(saItemArb, { minLength: 0, maxLength: 50 }), (items) => {
        const sorted1 = sortByStatusPriority(items);
        const sorted2 = sortByStatusPriority(sorted1);
        expect(sorted2).toEqual(sorted1);
      }),
      { numRuns: 100 },
    );
  });
});

// ─── Unit-Tests: sortByStatusPriority ────────────────────────────────
// Validates: Requirements 5.3

describe('sortByStatusPriority – Beispiel-Tests', () => {
  it('soll leeres Array unverändert zurückgeben', () => {
    expect(sortByStatusPriority([])).toEqual([]);
  });

  it('soll einzelnes Element unverändert zurückgeben', () => {
    const items = [{ status: 'NEU' }];
    expect(sortByStatusPriority(items)).toEqual([{ status: 'NEU' }]);
  });

  it('soll korrekt sortieren: IN_SCHAETZUNG vor GESCHAETZT vor NEU vor ABGESCHLOSSEN', () => {
    const items = [
      { status: 'ABGESCHLOSSEN', id: '4' },
      { status: 'NEU', id: '3' },
      { status: 'IN_SCHAETZUNG', id: '1' },
      { status: 'GESCHAETZT', id: '2' },
    ];
    const sorted = sortByStatusPriority(items);
    expect(sorted.map(i => i.status)).toEqual([
      'IN_SCHAETZUNG',
      'GESCHAETZT',
      'NEU',
      'ABGESCHLOSSEN',
    ]);
  });

  it('soll Elemente mit gleichem Status in relativer Reihenfolge belassen (stabile Sortierung)', () => {
    const items = [
      { status: 'NEU', id: 'a' },
      { status: 'NEU', id: 'b' },
      { status: 'IN_SCHAETZUNG', id: 'c' },
    ];
    const sorted = sortByStatusPriority(items);
    expect(sorted[0].id).toBe('c'); // IN_SCHAETZUNG first
    expect(sorted[1].id).toBe('a'); // NEU items keep order
    expect(sorted[2].id).toBe('b');
  });

  it('soll das Original-Array nicht verändern', () => {
    const items = [{ status: 'ABGESCHLOSSEN' }, { status: 'NEU' }];
    const original = [...items];
    sortByStatusPriority(items);
    expect(items).toEqual(original);
  });

  it('soll unbekannte Status ans Ende sortieren', () => {
    const items = [
      { status: 'UNKNOWN', id: '1' },
      { status: 'NEU', id: '2' },
    ];
    const sorted = sortByStatusPriority(items);
    expect(sorted[0].status).toBe('NEU');
    expect(sorted[1].status).toBe('UNKNOWN');
  });
});

// ─── Unit-Tests: getStatusLabel ──────────────────────────────────────
// Validates: Requirements 5.3

describe('getStatusLabel – Status-Label-Mapping', () => {
  it('soll "Neu" für NEU zurückgeben', () => {
    expect(getStatusLabel('NEU')).toBe('Neu');
  });

  it('soll "In Schätzung" für IN_SCHAETZUNG zurückgeben', () => {
    expect(getStatusLabel('IN_SCHAETZUNG')).toBe('In Schätzung');
  });

  it('soll "Geschätzt" für GESCHAETZT zurückgeben', () => {
    expect(getStatusLabel('GESCHAETZT')).toBe('Geschätzt');
  });

  it('soll "Abgeschlossen" für ABGESCHLOSSEN zurückgeben', () => {
    expect(getStatusLabel('ABGESCHLOSSEN')).toBe('Abgeschlossen');
  });

  it('soll unbekannten Status unverändert zurückgeben', () => {
    expect(getStatusLabel('CUSTOM')).toBe('CUSTOM');
  });
});

// ─── Unit-Tests: getStatusColor ──────────────────────────────────────
// Validates: Requirements 5.3

describe('getStatusColor – Status-Farb-Mapping', () => {
  it('soll #78909C für NEU zurückgeben', () => {
    expect(getStatusColor('NEU')).toBe('#78909C');
  });

  it('soll #FFA000 für IN_SCHAETZUNG zurückgeben', () => {
    expect(getStatusColor('IN_SCHAETZUNG')).toBe('#FFA000');
  });

  it('soll #1CB4C6 für GESCHAETZT zurückgeben', () => {
    expect(getStatusColor('GESCHAETZT')).toBe('#1CB4C6');
  });

  it('soll #B2D34A für ABGESCHLOSSEN zurückgeben', () => {
    expect(getStatusColor('ABGESCHLOSSEN')).toBe('#B2D34A');
  });

  it('soll #78909C als Fallback für unbekannten Status zurückgeben', () => {
    expect(getStatusColor('UNKNOWN')).toBe('#78909C');
  });
});
