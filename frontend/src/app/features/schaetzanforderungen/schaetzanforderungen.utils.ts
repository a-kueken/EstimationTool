// ── Pure functions for SA list sorting and status mapping ─────────────

const STATUS_PRIORITY: Record<string, number> = {
  IN_SCHAETZUNG: 0,
  GESCHAETZT: 1,
  NEU: 2,
  ABGESCHLOSSEN: 3,
};

/**
 * Sorts items by status priority.
 * Priority: IN_SCHAETZUNG (0) > GESCHAETZT (1) > NEU (2) > ABGESCHLOSSEN (3).
 * Unknown statuses get priority 99.
 */
export function sortByStatusPriority<T extends { status: string }>(items: T[]): T[] {
  return [...items].sort((a, b) => {
    const pa = STATUS_PRIORITY[a.status] ?? 99;
    const pb = STATUS_PRIORITY[b.status] ?? 99;
    return pa - pb;
  });
}

/**
 * Returns the human-readable label for a status code.
 */
export function getStatusLabel(status: string): string {
  switch (status) {
    case 'NEU': return 'Neu';
    case 'IN_SCHAETZUNG': return 'In Schätzung';
    case 'GESCHAETZT': return 'Geschätzt';
    case 'ABGESCHLOSSEN': return 'Abgeschlossen';
    default: return status;
  }
}

/**
 * Returns the hex color for a status code.
 */
export function getStatusColor(status: string): string {
  switch (status) {
    case 'IN_SCHAETZUNG': return '#FFA000';
    case 'GESCHAETZT': return '#1CB4C6';
    case 'ABGESCHLOSSEN': return '#B2D34A';
    case 'NEU': return '#78909C';
    default: return '#78909C';
  }
}
