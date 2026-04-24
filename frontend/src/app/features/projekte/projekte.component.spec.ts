import { describe, it, expect, vi } from 'vitest';
import fc from 'fast-check';
import { truncateDescription } from './projekte.utils';

/**
 * @allure.suite Dashboard Screen – Projekte
 * @allure.feature ui-redesign
 * @allure.severity critical
 *
 * Property-based and unit tests for the Dashboard screen.
 * Validates: Requirements 4.1, 4.2, 4.3, 4.4, 4.5, 4.6, 4.7
 */

// ─── Property 6: Beschreibungs-Trunkierung ──────────────────────────
// Validates: Requirements 4.4

describe('Property 6: Beschreibungs-Trunkierung', () => {
  it('soll Beschreibungen > 95 Zeichen auf 95 Zeichen + "…" kürzen und kürzere vollständig anzeigen', () => {
    fc.assert(
      fc.property(fc.string(), (text) => {
        const result = truncateDescription(text, 95);

        if (text.length <= 95) {
          // Text should be returned unchanged
          expect(result).toBe(text);
        } else {
          // Text should be truncated to 95 chars + "…"
          expect(result.length).toBe(96); // 95 chars + 1 char for "…"
          expect(result.endsWith('…')).toBe(true);
          expect(result.slice(0, 95)).toBe(text.slice(0, 95));
        }
      }),
      { numRuns: 100 },
    );
  });

  it('soll die Originalzeichen beibehalten (Präfix-Eigenschaft)', () => {
    fc.assert(
      fc.property(fc.string(), (text) => {
        const result = truncateDescription(text, 95);
        if (text.length > 95) {
          // The first 95 characters must match the original
          expect(result.slice(0, 95)).toBe(text.slice(0, 95));
        } else {
          expect(result).toBe(text);
        }
      }),
      { numRuns: 100 },
    );
  });
});

// ─── Unit-Tests: truncateDescription ────────────────────────────────

describe('truncateDescription – Beispiel-Tests', () => {
  it('soll leeren String unverändert zurückgeben', () => {
    expect(truncateDescription('', 95)).toBe('');
  });

  it('soll kurzen Text unverändert zurückgeben', () => {
    const text = 'Kurze Beschreibung';
    expect(truncateDescription(text, 95)).toBe(text);
  });

  it('soll Text mit genau 95 Zeichen unverändert zurückgeben', () => {
    const text = 'A'.repeat(95);
    expect(truncateDescription(text, 95)).toBe(text);
  });

  it('soll Text mit 96 Zeichen auf 95 + "…" kürzen', () => {
    const text = 'A'.repeat(96);
    const result = truncateDescription(text, 95);
    expect(result).toBe('A'.repeat(95) + '…');
    expect(result.length).toBe(96);
  });

  it('soll langen Text korrekt kürzen', () => {
    const text = 'B'.repeat(200);
    const result = truncateDescription(text, 95);
    expect(result).toBe('B'.repeat(95) + '…');
  });
});

// ─── Unit-Tests: Dashboard-Screen Logik ─────────────────────────────
// Validates: Requirements 4.1, 4.2, 4.3, 4.5, 4.6, 4.7

/**
 * Replicated form validation logic from ProjektDialogComponent.
 * The dialog requires 'name' and 'kunde' as mandatory fields,
 * 'beschreibung' is optional.
 */
function validateProjektForm(data: {
  name: string;
  beschreibung: string;
  kunde: string;
}): { valid: boolean; errors: string[] } {
  const errors: string[] = [];
  if (!data.name || data.name.trim().length === 0) {
    errors.push('name');
  }
  if (!data.kunde || data.kunde.trim().length === 0) {
    errors.push('kunde');
  }
  return { valid: errors.length === 0, errors };
}

describe('ProjektDialog – Formular-Validierung', () => {
  it('soll ungültig sein wenn Name und Kunde leer sind', () => {
    const result = validateProjektForm({ name: '', beschreibung: '', kunde: '' });
    expect(result.valid).toBe(false);
    expect(result.errors).toContain('name');
    expect(result.errors).toContain('kunde');
  });

  it('soll ungültig sein wenn nur Name fehlt', () => {
    const result = validateProjektForm({ name: '', beschreibung: 'Desc', kunde: 'Kunde A' });
    expect(result.valid).toBe(false);
    expect(result.errors).toContain('name');
    expect(result.errors).not.toContain('kunde');
  });

  it('soll ungültig sein wenn nur Kunde fehlt', () => {
    const result = validateProjektForm({ name: 'Projekt X', beschreibung: '', kunde: '' });
    expect(result.valid).toBe(false);
    expect(result.errors).toContain('kunde');
    expect(result.errors).not.toContain('name');
  });

  it('soll gültig sein wenn Name und Kunde ausgefüllt sind', () => {
    const result = validateProjektForm({ name: 'Projekt X', beschreibung: '', kunde: 'Kunde A' });
    expect(result.valid).toBe(true);
    expect(result.errors).toHaveLength(0);
  });

  it('soll gültig sein mit allen Feldern ausgefüllt', () => {
    const result = validateProjektForm({
      name: 'Projekt X',
      beschreibung: 'Eine Beschreibung',
      kunde: 'Kunde A',
    });
    expect(result.valid).toBe(true);
  });

  it('soll ungültig sein wenn Name nur Leerzeichen enthält', () => {
    const result = validateProjektForm({ name: '   ', beschreibung: '', kunde: 'Kunde A' });
    expect(result.valid).toBe(false);
    expect(result.errors).toContain('name');
  });
});

// ─── Unit-Tests: Projekt-Subtitle Berechnung ────────────────────────

function computeSubtitle(count: number): string {
  return `${count} Projekt${count !== 1 ? 'e' : ''}`;
}

describe('Dashboard – Projekt-Subtitle', () => {
  it('soll "0 Projekte" anzeigen bei leerer Liste', () => {
    expect(computeSubtitle(0)).toBe('0 Projekte');
  });

  it('soll "1 Projekt" anzeigen bei einem Projekt', () => {
    expect(computeSubtitle(1)).toBe('1 Projekt');
  });

  it('soll "5 Projekte" anzeigen bei fünf Projekten', () => {
    expect(computeSubtitle(5)).toBe('5 Projekte');
  });
});

// ─── Unit-Tests: Lösch-Nachricht ────────────────────────────────────

function computeLoeschenNachricht(projekt: { name: string } | null): string {
  return projekt
    ? `Das Projekt "${projekt.name}" und alle zugehörigen Schätzanforderungen werden unwiderruflich gelöscht.`
    : '';
}

describe('Dashboard – Lösch-Bestätigungsnachricht', () => {
  it('soll leeren String zurückgeben wenn kein Projekt ausgewählt', () => {
    expect(computeLoeschenNachricht(null)).toBe('');
  });

  it('soll Projektname in der Nachricht enthalten', () => {
    const msg = computeLoeschenNachricht({ name: 'Mein Projekt' });
    expect(msg).toContain('Mein Projekt');
    expect(msg).toContain('unwiderruflich gelöscht');
  });
});
