import { Component, computed, input } from '@angular/core';

const STATUS_COLORS: Record<string, string> = {
  'Neu': '#78909C',
  'Offen': '#78909C',
  'In Schätzung': '#FFA000',
  'In Bearbeitung': '#FFA000',
  'Geschätzt': '#1CB4C6',
  'Abgeschlossen': '#B2D34A',
};

const DEFAULT_COLOR = '#78909C';

/**
 * Returns the hex color for a given status string.
 * Falls back to #78909C (tertiary) for unknown statuses.
 */
export function getStatusColor(status: string): string {
  return Object.hasOwn(STATUS_COLORS, status) ? STATUS_COLORS[status] : DEFAULT_COLOR;
}

@Component({
  selector: 'app-badge',
  standalone: true,
  template: `
    <span
      class="badge"
      [class.badge--small]="small()"
      [style.background]="bgColor()"
      [style.color]="color()"
    >
      <span class="badge__dot" [style.background]="color()"></span>
      {{ status() }}
    </span>
  `,
  styles: `
    .badge {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 4px 12px;
      border-radius: var(--radius-badge, 20px);
      font-size: 0.8125rem;
      font-weight: 500;
      line-height: 1;
      white-space: nowrap;
    }

    .badge--small {
      padding: 2px 8px;
      font-size: 0.6875rem;
      gap: 4px;
    }

    .badge__dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      flex-shrink: 0;
    }
  `,
})
export class BadgeComponent {
  readonly status = input.required<string>();
  readonly small = input(false);

  protected readonly color = computed(() => getStatusColor(this.status()));
  protected readonly bgColor = computed(() => `${getStatusColor(this.status())}26`);
}
