import { Component, computed, input } from '@angular/core';

/**
 * Pure function to calculate progress bar percentage and color.
 * Exported for property-based testing.
 */
export function berechneProgressBar(
  value: number,
  total: number,
): { pct: number; color: string } {
  if (total === 0) {
    return { pct: 0, color: '#78909C' };
  }
  const pct = Math.round((value / total) * 100);
  if (pct === 100) {
    return { pct, color: '#B2D34A' };
  }
  if (pct > 0) {
    return { pct, color: '#FFA000' };
  }
  return { pct: 0, color: '#78909C' };
}

@Component({
  selector: 'app-progress-bar',
  standalone: true,
  template: `
    <div
      class="progress"
      role="progressbar"
      [attr.aria-valuenow]="progress().pct"
      aria-valuemin="0"
      aria-valuemax="100"
    >
      <div
        class="progress__fill"
        [style.width.%]="progress().pct"
        [style.background]="effectiveColor()"
      ></div>
    </div>
  `,
  styles: `
    .progress {
      width: 100%;
      height: 6px;
      background: var(--color-border);
      border-radius: 3px;
      overflow: hidden;
    }

    .progress__fill {
      height: 100%;
      border-radius: 3px;
      transition: width 0.3s ease;
    }
  `,
})
export class ProgressBarComponent {
  readonly value = input.required<number>();
  readonly total = input.required<number>();
  readonly color = input<string | undefined>(undefined);

  protected readonly progress = computed(() =>
    berechneProgressBar(this.value(), this.total()),
  );

  protected readonly effectiveColor = computed(
    () => this.color() ?? this.progress().color,
  );
}
