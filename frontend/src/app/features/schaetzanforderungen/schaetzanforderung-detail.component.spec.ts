import { describe, it, expect } from 'vitest';
import fc from 'fast-check';
import {
  getActionButtons,
  isStartButtonEnabled,
  berechneSchaetzerZusammenfassung,
} from './schaetzanforderung-detail.utils';

/**
 * @allure.suite Estimation-Detail-Screen – SchaetzanforderungDetail
 * @allure.feature ui-redesign
 * @allure.severity critical
 *
 * Property-based and unit tests for the Estimation Detail screen.
 * Validates: Requirements 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 6.9, 6.10, 6.11, 6.12
 */

// ── Status constants ─────────────────────────────────────────────────

const ALL_SA_STATUSES = ['NEU', 'IN_SCHAETZUNG', 'GESCHAETZT', 'ABGESCHLOSSEN'] as const;

const EXPECTED_BUTTONS: Record<string, string[]> = {
  NEU: ['Schätzung starten'],
  IN_SCHAETZUNG: ['Schätzung beenden', 'Schätzer-Ansicht'],
  GESCHAETZT: ['Konsolidierung starten'],
  ABGESCHLOSSEN: ['Excel-Export', 'Ergebnis anzeigen'],
};

const SCHAETZER_STATUSES = ['ABGESCHLOSSEN', 'IN_BEARBEITUNG', 'OFFEN'] as const;

// ── Arbitrary generators ─────────────────────────────────────────────

const saStatusArb = fc.constantFrom(...ALL_SA_STATUSES);
const kannStartenArb = fc.boolean();
const schaetzerStatusArb = fc.constantFrom(...SCHAETZER_STATUSES);

const schaetzerStatusEntryArb = fc.record({
  status: schaetzerStatusArb,
});

// ─── Property 8: Status-abhängige UI-Steuerung ──────────────────────
// **Validates: Requirements 6.2, 6.4**

describe('Property 8: Status-abhängige UI-Steuerung', () => {
  it('soll für jeden gültigen Status die korrekte Menge von Action-Buttons zurückgeben', () => {
    fc.assert(
      fc.property(saStatusArb, kannStartenArb, (status, kannStarten) => {
        const buttons = getActionButtons(status, kannStarten);
        const expected = EXPECTED_BUTTONS[status];

        expect(buttons).toEqual(expected);
      }),
      { numRuns: 100 },
    );
  });

  it('soll im Status NEU "Schätzung starten" genau dann aktiviert sein, wenn kannStarten=true', () => {
    fc.assert(
      fc.property(kannStartenArb, (kannStarten) => {
        const enabled = isStartButtonEnabled('NEU', kannStarten);
        expect(enabled).toBe(kannStarten);
      }),
      { numRuns: 100 },
    );
  });

  it('soll für Nicht-NEU-Status den Start-Button immer deaktiviert haben', () => {
    const nonNeuStatus = fc.constantFrom('IN_SCHAETZUNG', 'GESCHAETZT', 'ABGESCHLOSSEN');
    fc.assert(
      fc.property(nonNeuStatus, kannStartenArb, (status, kannStarten) => {
        const enabled = isStartButtonEnabled(status, kannStarten);
        expect(enabled).toBe(false);
      }),
      { numRuns: 100 },
    );
  });

  it('soll für jeden Status eine nicht-leere Button-Liste zurückgeben', () => {
    fc.assert(
      fc.property(saStatusArb, (status) => {
        const buttons = getActionButtons(status, true);
        expect(buttons.length).toBeGreaterThan(0);
      }),
      { numRuns: 100 },
    );
  });
});


// ─── Property 9: Schätzer-Status-Zusammenfassung ────────────────────
// **Validates: Requirements 6.12**

describe('Property 9: Schätzer-Status-Zusammenfassung', () => {
  it('soll die Summe aller Kategorien gleich der Gesamtanzahl der Schätzer sein', () => {
    fc.assert(
      fc.property(
        fc.array(schaetzerStatusEntryArb, { minLength: 0, maxLength: 100 }),
        (statusListe) => {
          const result = berechneSchaetzerZusammenfassung(statusListe);
          const summe = result.abgeschlossen + result.inBearbeitung + result.offen;
          expect(summe).toBe(statusListe.length);
        },
      ),
      { numRuns: 100 },
    );
  });

  it('soll ABGESCHLOSSEN-Einträge korrekt zählen', () => {
    fc.assert(
      fc.property(
        fc.array(schaetzerStatusEntryArb, { minLength: 0, maxLength: 100 }),
        (statusListe) => {
          const result = berechneSchaetzerZusammenfassung(statusListe);
          const expectedAbgeschlossen = statusListe.filter(
            (s) => s.status === 'ABGESCHLOSSEN',
          ).length;
          expect(result.abgeschlossen).toBe(expectedAbgeschlossen);
        },
      ),
      { numRuns: 100 },
    );
  });

  it('soll IN_BEARBEITUNG-Einträge korrekt zählen', () => {
    fc.assert(
      fc.property(
        fc.array(schaetzerStatusEntryArb, { minLength: 0, maxLength: 100 }),
        (statusListe) => {
          const result = berechneSchaetzerZusammenfassung(statusListe);
          const expectedInBearbeitung = statusListe.filter(
            (s) => s.status === 'IN_BEARBEITUNG',
          ).length;
          expect(result.inBearbeitung).toBe(expectedInBearbeitung);
        },
      ),
      { numRuns: 100 },
    );
  });

  it('soll alle anderen Status als OFFEN zählen', () => {
    fc.assert(
      fc.property(
        fc.array(schaetzerStatusEntryArb, { minLength: 0, maxLength: 100 }),
        (statusListe) => {
          const result = berechneSchaetzerZusammenfassung(statusListe);
          const expectedOffen = statusListe.filter(
            (s) => s.status !== 'ABGESCHLOSSEN' && s.status !== 'IN_BEARBEITUNG',
          ).length;
          expect(result.offen).toBe(expectedOffen);
        },
      ),
      { numRuns: 100 },
    );
  });

  it('soll alle Zähler als nicht-negativ zurückgeben', () => {
    fc.assert(
      fc.property(
        fc.array(schaetzerStatusEntryArb, { minLength: 0, maxLength: 100 }),
        (statusListe) => {
          const result = berechneSchaetzerZusammenfassung(statusListe);
          expect(result.abgeschlossen).toBeGreaterThanOrEqual(0);
          expect(result.inBearbeitung).toBeGreaterThanOrEqual(0);
          expect(result.offen).toBeGreaterThanOrEqual(0);
        },
      ),
      { numRuns: 100 },
    );
  });
});

// ─── Unit-Tests: getActionButtons ────────────────────────────────────
// Validates: Requirements 6.2, 6.4, 6.5, 6.6, 6.7

describe('getActionButtons – Beispiel-Tests', () => {
  it('soll für NEU ["Schätzung starten"] zurückgeben', () => {
    expect(getActionButtons('NEU', false)).toEqual(['Schätzung starten']);
  });

  it('soll für IN_SCHAETZUNG ["Schätzung beenden", "Schätzer-Ansicht"] zurückgeben', () => {
    expect(getActionButtons('IN_SCHAETZUNG', false)).toEqual([
      'Schätzung beenden',
      'Schätzer-Ansicht',
    ]);
  });

  it('soll für GESCHAETZT ["Konsolidierung starten"] zurückgeben', () => {
    expect(getActionButtons('GESCHAETZT', false)).toEqual(['Konsolidierung starten']);
  });

  it('soll für ABGESCHLOSSEN ["Excel-Export", "Ergebnis anzeigen"] zurückgeben', () => {
    expect(getActionButtons('ABGESCHLOSSEN', false)).toEqual([
      'Excel-Export',
      'Ergebnis anzeigen',
    ]);
  });

  it('soll für unbekannten Status leeres Array zurückgeben', () => {
    expect(getActionButtons('UNKNOWN', false)).toEqual([]);
  });

  it('soll für NEU mit kannStarten=true dieselben Buttons zurückgeben', () => {
    expect(getActionButtons('NEU', true)).toEqual(['Schätzung starten']);
  });
});

// ─── Unit-Tests: isStartButtonEnabled ────────────────────────────────
// Validates: Requirements 6.4

describe('isStartButtonEnabled – Beispiel-Tests', () => {
  it('soll true zurückgeben wenn Status=NEU und kannStarten=true', () => {
    expect(isStartButtonEnabled('NEU', true)).toBe(true);
  });

  it('soll false zurückgeben wenn Status=NEU und kannStarten=false', () => {
    expect(isStartButtonEnabled('NEU', false)).toBe(false);
  });

  it('soll false zurückgeben wenn Status=IN_SCHAETZUNG', () => {
    expect(isStartButtonEnabled('IN_SCHAETZUNG', true)).toBe(false);
  });

  it('soll false zurückgeben wenn Status=GESCHAETZT', () => {
    expect(isStartButtonEnabled('GESCHAETZT', true)).toBe(false);
  });

  it('soll false zurückgeben wenn Status=ABGESCHLOSSEN', () => {
    expect(isStartButtonEnabled('ABGESCHLOSSEN', true)).toBe(false);
  });
});

// ─── Unit-Tests: berechneSchaetzerZusammenfassung ────────────────────
// Validates: Requirements 6.12

describe('berechneSchaetzerZusammenfassung – Beispiel-Tests', () => {
  it('soll für leere Liste alle Zähler auf 0 setzen', () => {
    expect(berechneSchaetzerZusammenfassung([])).toEqual({
      abgeschlossen: 0,
      inBearbeitung: 0,
      offen: 0,
    });
  });

  it('soll einen einzelnen ABGESCHLOSSEN-Eintrag korrekt zählen', () => {
    expect(
      berechneSchaetzerZusammenfassung([{ status: 'ABGESCHLOSSEN' }]),
    ).toEqual({ abgeschlossen: 1, inBearbeitung: 0, offen: 0 });
  });

  it('soll einen einzelnen IN_BEARBEITUNG-Eintrag korrekt zählen', () => {
    expect(
      berechneSchaetzerZusammenfassung([{ status: 'IN_BEARBEITUNG' }]),
    ).toEqual({ abgeschlossen: 0, inBearbeitung: 1, offen: 0 });
  });

  it('soll einen einzelnen OFFEN-Eintrag korrekt zählen', () => {
    expect(
      berechneSchaetzerZusammenfassung([{ status: 'OFFEN' }]),
    ).toEqual({ abgeschlossen: 0, inBearbeitung: 0, offen: 1 });
  });

  it('soll gemischte Status korrekt zählen', () => {
    const liste = [
      { status: 'ABGESCHLOSSEN' },
      { status: 'IN_BEARBEITUNG' },
      { status: 'OFFEN' },
      { status: 'ABGESCHLOSSEN' },
      { status: 'OFFEN' },
    ];
    expect(berechneSchaetzerZusammenfassung(liste)).toEqual({
      abgeschlossen: 2,
      inBearbeitung: 1,
      offen: 2,
    });
  });

  it('soll unbekannte Status als OFFEN zählen', () => {
    const liste = [
      { status: 'ARCHIVIERT' },
      { status: 'CUSTOM' },
    ];
    expect(berechneSchaetzerZusammenfassung(liste)).toEqual({
      abgeschlossen: 0,
      inBearbeitung: 0,
      offen: 2,
    });
  });
});
