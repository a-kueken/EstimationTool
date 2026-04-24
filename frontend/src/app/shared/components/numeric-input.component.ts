import { Component, input, output } from '@angular/core';

/**
 * Parses a string value to a number, returning 0 for NaN.
 * Exported for unit testing without injection context.
 */
export function parseNumericValue(raw: string): number {
  const num = parseFloat(raw);
  return isNaN(num) ? 0 : num;
}

@Component({
  selector: 'app-numeric-input',
  standalone: true,
  template: `
    <input
      type="number"
      [value]="value()"
      [placeholder]="placeholder()"
      [disabled]="disabled()"
      [min]="min()"
      [step]="step()"
      [style.text-align]="'center'"
      [style.font-family]="'DM Mono, monospace'"
      (input)="onInput($event)"
    />
  `,
  styles: `
    input {
      width: 100px;
      padding: 10px 14px;
      background: var(--color-bg-primary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-input, 8px);
      color: var(--color-text-primary);
      font-size: 0.9375rem;
      line-height: 1.4;
      outline: none;
      transition: border-color 0.15s ease;
    }

    input::placeholder {
      color: var(--color-text-tertiary);
    }

    input:focus {
      border-color: var(--color-orange);
    }

    input:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    /* Hide number input spinners */
    input::-webkit-outer-spin-button,
    input::-webkit-inner-spin-button {
      -webkit-appearance: none;
      margin: 0;
    }

    input[type='number'] {
      -moz-appearance: textfield;
    }
  `,
})
export class NumericInputComponent {
  readonly value = input<number>(0);
  readonly placeholder = input<string>('');
  readonly disabled = input(false);
  readonly min = input(0);
  readonly step = input(0.5);

  readonly valueChange = output<number>();

  onInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.valueChange.emit(parseNumericValue(target.value));
  }
}
