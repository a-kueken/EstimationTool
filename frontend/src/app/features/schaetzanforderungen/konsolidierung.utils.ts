/**
 * Pure functions for the Consolidation View (Konsolidierung).
 * Extracted for property-based testing.
 */

export interface MinMaxMittelErgebnis {
  min: number;
  mittel: number;
  max: number;
}

/**
 * Calculates min, average (rounded to 1 decimal), and max for a non-empty array of values.
 * Returns { min: 0, mittel: 0, max: 0 } for empty arrays.
 */
export function berechneMinMaxMittel(werte: number[]): MinMaxMittelErgebnis {
  if (werte.length === 0) {
    return { min: 0, mittel: 0, max: 0 };
  }

  const min = Math.min(...werte);
  const max = Math.max(...werte);
  const sum = werte.reduce((acc, v) => acc + v, 0);
  const mittel = Math.round((sum / werte.length) * 10) / 10;

  return { min, mittel, max };
}

export interface KonsolidierungsGruppeInput {
  anforderungIds: string[];
}

export interface KonsolidierungsSummenErgebnis {
  gruppenSummen: Record<string, number>;
  gesamt: number;
}

/**
 * Calculates group subtotals and overall total from final PT values.
 *
 * For each group (identified by index), the sum is the total of all final values
 * for requirements in that group. The total is the sum of all group sums.
 * Missing values in finaleWerte are treated as 0.
 */
export function berechneKonsolidierungsSummen(
  gruppen: Array<{ anforderungIds: string[] }>,
  finaleWerte: Record<string, number>,
): KonsolidierungsSummenErgebnis {
  const gruppenSummen: Record<string, number> = {};
  let gesamt = 0;

  for (let i = 0; i < gruppen.length; i++) {
    const gruppe = gruppen[i];
    let gruppenSumme = 0;
    for (const anfId of gruppe.anforderungIds) {
      gruppenSumme += finaleWerte[anfId] ?? 0;
    }
    gruppenSummen[String(i)] = gruppenSumme;
    gesamt += gruppenSumme;
  }

  return { gruppenSummen, gesamt };
}
