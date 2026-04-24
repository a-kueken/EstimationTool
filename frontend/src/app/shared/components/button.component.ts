import { Component, computed, input } from '@angular/core';

export type ButtonVariant = 'primary' | 'secondary' | 'ghost' | 'danger' | 'teal' | 'lime' | 'amber';
export type ButtonSize = 'sm' | 'md' | 'lg';

const VARIANT_STYLES: Record<ButtonVariant, { bg: string; color: string; border: string }> = {
  primary:   { bg: '#FF682D', color: '#FFFFFF', border: 'none' },
  secondary: { bg: 'transparent', color: '#B0BEC5', border: '1px solid var(--color-border)' },
  ghost:     { bg: 'transparent', color: '#B0BEC5', border: 'none' },
  danger:    { bg: '#FF232F', color: '#FFFFFF', border: 'none' },
  teal:      { bg: '#1CB4C6', color: '#FFFFFF', border: 'none' },
  lime:      { bg: '#B2D34A', color: '#000000', border: 'none' },
  amber:     { bg: '#FFA000', color: '#000000', border: 'none' },
};

const SIZE_STYLES: Record<ButtonSize, { padding: string; fontSize: string }> = {
  sm: { padding: '4px 12px',  fontSize: '0.8125rem' },
  md: { padding: '8px 20px',  fontSize: '0.875rem' },
  lg: { padding: '12px 28px', fontSize: '1rem' },
};

/**
 * Returns the style properties for a given button variant.
 * Exported as a pure function for property-based testing.
 */
export function getButtonStyles(variant: string): { bg: string; color: string; border: string } {
  return Object.hasOwn(VARIANT_STYLES, variant)
    ? VARIANT_STYLES[variant as ButtonVariant]
    : VARIANT_STYLES['primary'];
}

@Component({
  selector: 'app-button',
  standalone: true,
  template: `
    <button
      [disabled]="disabled()"
      [style.background]="styles().bg"
      [style.color]="styles().color"
      [style.border]="styles().border"
      [style.padding]="sizeStyles().padding"
      [style.font-size]="sizeStyles().fontSize"
      [style.width]="fullWidth() ? '100%' : 'auto'"
      [class.btn--disabled]="disabled()"
    >
      <ng-content />
    </button>
  `,
  styles: `
    button {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 6px;
      border-radius: var(--radius-input, 8px);
      font-family: inherit;
      font-weight: 500;
      line-height: 1;
      white-space: nowrap;
      cursor: pointer;
      transition: opacity 0.15s ease;
    }

    button:hover:not(:disabled) {
      opacity: 0.9;
    }

    button.btn--disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  `,
})
export class ButtonComponent {
  readonly variant = input<ButtonVariant>('primary');
  readonly size = input<ButtonSize>('md');
  readonly disabled = input(false);
  readonly fullWidth = input(false);

  protected readonly styles = computed(() => getButtonStyles(this.variant()));
  protected readonly sizeStyles = computed(() => SIZE_STYLES[this.size()]);
}
