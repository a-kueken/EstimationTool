/**
 * Pure functions for the Estimator View (Schätzer-Ansicht).
 * Extracted for property-based testing.
 */

export interface GruppeInput {
  id: string;
  anforderungen: Array<{ id: string }>;
}

export interface PTSummenErgebnis {
  gruppenSummen: Record<string, number>;
  gesamt: number;
}

/**
 * Calculates group sums and total effort from PT values.
 *
 * For each group, the sum is the total of all PT values for requirements in that group.
 * The total is the sum of all group sums.
 * Null values are treated as 0.
 */
export function berechnePTSummen(
  gruppen: GruppeInput[],
  werte: Record<string, number | null>,
): PTSummenErgebnis {
  const gruppenSummen: Record<string, number> = {};
  let gesamt = 0;

  for (const gruppe of gruppen) {
    let gruppenSumme = 0;
    for (const anf of gruppe.anforderungen) {
      gruppenSumme += werte[anf.id] ?? 0;
    }
    gruppenSummen[gruppe.id] = gruppenSumme;
    gesamt += gruppenSumme;
  }

  return { gruppenSummen, gesamt };
}
