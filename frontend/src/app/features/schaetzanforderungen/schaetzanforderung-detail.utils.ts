// ── Pure functions for Estimation-Detail status-dependent UI logic ────

/**
 * Returns the array of action button labels for a given SA status.
 * In status NEU, the "Schätzung starten" button is included but its
 * enabled/disabled state depends on `kannStarten`.
 *
 * @param status - The current SA status code
 * @param kannStarten - Whether the estimation can be started (≥1 group with ≥1 requirement and ≥1 estimator)
 * @returns Array of button label strings for the given status
 */
export function getActionButtons(status: string, kannStarten: boolean): string[] {
  switch (status) {
    case 'NEU':
      return ['Schätzung starten'];
    case 'IN_SCHAETZUNG':
      return ['Schätzung beenden', 'Schätzer-Ansicht'];
    case 'GESCHAETZT':
      return ['Konsolidierung starten'];
    case 'ABGESCHLOSSEN':
      return ['Excel-Export', 'Ergebnis anzeigen'];
    default:
      return [];
  }
}

/**
 * Determines whether the "Schätzung starten" button should be enabled.
 * Requires at least one group with at least one requirement AND at least one estimator.
 *
 * @param status - The current SA status code
 * @param kannStarten - Whether preconditions are met
 * @returns true if the start button should be enabled
 */
export function isStartButtonEnabled(status: string, kannStarten: boolean): boolean {
  return status === 'NEU' && kannStarten;
}

/**
 * Counts estimators by status category for the summary cards.
 * Categories: ABGESCHLOSSEN → abgeschlossen, IN_BEARBEITUNG → inBearbeitung, everything else → offen.
 *
 * @param statusListe - Array of objects with a `status` string property
 * @returns Object with counts for each category
 */
export function berechneSchaetzerZusammenfassung(
  statusListe: Array<{ status: string }>,
): { abgeschlossen: number; inBearbeitung: number; offen: number } {
  let abgeschlossen = 0;
  let inBearbeitung = 0;
  let offen = 0;

  for (const entry of statusListe) {
    switch (entry.status) {
      case 'ABGESCHLOSSEN':
        abgeschlossen++;
        break;
      case 'IN_BEARBEITUNG':
        inBearbeitung++;
        break;
      default:
        offen++;
        break;
    }
  }

  return { abgeschlossen, inBearbeitung, offen };
}
