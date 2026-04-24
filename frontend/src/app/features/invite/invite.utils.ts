/**
 * Pure functions for the Invite component.
 * Extracted for unit testing without Angular DI context.
 */

/**
 * Maps internal status codes to display labels.
 */
export function statusLabel(status: string): string {
  switch (status) {
    case 'OFFEN': return 'Offen';
    case 'IN_BEARBEITUNG': return 'In Bearbeitung';
    case 'ABGESCHLOSSEN': return 'Abgeschlossen';
    case 'ARCHIVIERT': return 'Archiviert';
    default: return status;
  }
}

/**
 * Maps internal status codes to badge-compatible display labels.
 * Uses Badge component's known status strings for correct color mapping.
 */
export function statusBadgeLabel(status: string): string {
  switch (status) {
    case 'OFFEN': return 'Offen';
    case 'IN_BEARBEITUNG': return 'In Bearbeitung';
    case 'ABGESCHLOSSEN': return 'Abgeschlossen';
    case 'ARCHIVIERT': return 'Neu'; // fallback to grey
    default: return 'Offen';
  }
}
