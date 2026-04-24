import { Component, computed, input } from '@angular/core';

export type BannerType = 'info' | 'warn' | 'success' | 'error';

const BANNER_META: Record<BannerType, { icon: string; color: string }> = {
  info:    { icon: 'ℹ️', color: '#1CB4C6' },
  warn:    { icon: '⚠️', color: '#FFA000' },
  success: { icon: '✅', color: '#B2D34A' },
  error:   { icon: '❌', color: '#FF232F' },
};

/**
 * Pure function to get banner icon and color for a given type.
 * Exported for property-based testing.
 */
export function getBannerMeta(type: string): { icon: string; color: string } {
  if (Object.hasOwn(BANNER_META, type)) {
    return BANNER_META[type as BannerType];
  }
  return BANNER_META['info'];
}

@Component({
  selector: 'app-banner',
  standalone: true,
  template: `
    <div
      class="banner"
      [style.border-left-color]="meta().color"
      [style.background]="meta().color + '14'"
      role="status"
      aria-live="polite"
    >
      <span class="banner__icon">{{ meta().icon }}</span>
      <div class="banner__content">
        <ng-content />
      </div>
    </div>
  `,
  styles: `
    .banner {
      display: flex;
      align-items: flex-start;
      gap: 0.75rem;
      padding: 0.875rem 1rem;
      border-radius: var(--radius-input, 8px);
      border-left: 3px solid;
    }

    .banner__icon {
      font-size: 1rem;
      line-height: 1.4;
      flex-shrink: 0;
    }

    .banner__content {
      color: var(--color-text-secondary);
      font-size: 0.875rem;
      line-height: 1.5;
    }
  `,
})
export class BannerComponent {
  readonly type = input<BannerType>('info');

  protected readonly meta = computed(() => getBannerMeta(this.type()));
}
