import { describe, it, expect } from 'vitest';
import { statusLabel, statusBadgeLabel } from './invite.utils';
import { berechnePTSummen, GruppeInput } from '../schaetzanforderungen/schaetzer-ansicht.utils';

/**
 * @allure.suite Invite Component
 * @allure.feature ui-redesign
 * @allure.severity critical
 */
describe('Invite – Pure Logic: gruppensumme / gesamtsumme', () => {
  /**
   * **Validates: Requirements 10.3, 10.4**
   *
   * Uses the shared berechnePTSummen function (same as Estimator-View).
   */
  it('berechnet Gruppensumme korrekt für eine Gruppe', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }, { id: 'a3' }] },
    ];
    const werte: Record<string, number | null> = { a1: 2, a2: 3.5, a3: 1 };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(6.5);
    expect(result.gesamt).toBe(6.5);
  });

  it('berechnet Gesamtsumme über mehrere Gruppen', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }] },
      { id: 'g2', anforderungen: [{ id: 'a2' }, { id: 'a3' }] },
    ];
    const werte: Record<string, number | null> = { a1: 5, a2: 2.5, a3: 3 };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(5);
    expect(result.gruppenSummen['g2']).toBe(5.5);
    expect(result.gesamt).toBe(10.5);
  });

  it('behandelt null-Werte als 0 in der Summe', () => {
    const gruppen: GruppeInput[] = [
      { id: 'g1', anforderungen: [{ id: 'a1' }, { id: 'a2' }] },
    ];
    const werte: Record<string, number | null> = { a1: 4, a2: null };

    const result = berechnePTSummen(gruppen, werte);
    expect(result.gruppenSummen['g1']).toBe(4);
    expect(result.gesamt).toBe(4);
  });

  it('gibt 0 zurück bei leeren Gruppen', () => {
    const result = berechnePTSummen([], {});
    expect(result.gruppenSummen).toEqual({});
    expect(result.gesamt).toBe(0);
  });

  it('gibt 0 zurück bei Gruppe ohne Anforderungen', () => {
    const gruppen: GruppeInput[] = [{ id: 'g1', anforderungen: [] }];
    const result = berechnePTSummen(gruppen, {});
    expect(result.gruppenSummen['g1']).toBe(0);
    expect(result.gesamt).toBe(0);
  });
});

/**
 * @allure.suite Invite Component
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('Invite – statusLabel Mapping', () => {
  /**
   * **Validates: Requirements 10.1**
   */
  it('mappt OFFEN auf "Offen"', () => {
    expect(statusLabel('OFFEN')).toBe('Offen');
  });

  it('mappt IN_BEARBEITUNG auf "In Bearbeitung"', () => {
    expect(statusLabel('IN_BEARBEITUNG')).toBe('In Bearbeitung');
  });

  it('mappt ABGESCHLOSSEN auf "Abgeschlossen"', () => {
    expect(statusLabel('ABGESCHLOSSEN')).toBe('Abgeschlossen');
  });

  it('mappt ARCHIVIERT auf "Archiviert"', () => {
    expect(statusLabel('ARCHIVIERT')).toBe('Archiviert');
  });

  it('gibt unbekannten Status unverändert zurück', () => {
    expect(statusLabel('UNKNOWN')).toBe('UNKNOWN');
  });
});

/**
 * @allure.suite Invite Component
 * @allure.feature ui-redesign
 * @allure.severity normal
 */
describe('Invite – statusBadgeLabel Mapping', () => {
  /**
   * **Validates: Requirements 10.1**
   */
  it('mappt OFFEN auf Badge-Label "Offen"', () => {
    expect(statusBadgeLabel('OFFEN')).toBe('Offen');
  });

  it('mappt IN_BEARBEITUNG auf Badge-Label "In Bearbeitung"', () => {
    expect(statusBadgeLabel('IN_BEARBEITUNG')).toBe('In Bearbeitung');
  });

  it('mappt ABGESCHLOSSEN auf Badge-Label "Abgeschlossen"', () => {
    expect(statusBadgeLabel('ABGESCHLOSSEN')).toBe('Abgeschlossen');
  });

  it('mappt ARCHIVIERT auf Badge-Label "Neu" (grey fallback)', () => {
    expect(statusBadgeLabel('ARCHIVIERT')).toBe('Neu');
  });

  it('mappt unbekannten Status auf "Offen" als Fallback', () => {
    expect(statusBadgeLabel('SOMETHING_ELSE')).toBe('Offen');
  });
});
