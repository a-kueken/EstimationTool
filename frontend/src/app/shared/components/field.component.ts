import { Component, input } from '@angular/core';

/**
 * Returns the label text in uppercase with an optional asterisk for required fields.
 * Exported as a pure function for property-based testing.
 */
export function formatFieldLabel(label: string, required: boolean): string {
  const upper = label.toUpperCase();
  return required ? `${upper} *` : upper;
}

@Component({
  selector: 'app-field',
  standalone: true,
  template: `
    <div class="field">
      <label class="field__label">
        {{ label().toUpperCase() }}
        @if (required()) {
          <span class="field__required" aria-hidden="true">*</span>
        }
      </label>
      <ng-content />
      @if (hint()) {
        <span class="field__hint">{{ hint() }}</span>
      }
    </div>
  `,
  styles: `
    .field {
      display: flex;
      flex-direction: column;
    }

    .field__label {
      text-transform: uppercase;
      font-size: 0.75rem;
      font-weight: 600;
      letter-spacing: 0.05em;
      color: var(--color-text-secondary);
      margin-bottom: 6px;
    }

    .field__required {
      color: var(--color-red, #FF232F);
      margin-left: 2px;
    }

    .field__hint {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      margin-top: 4px;
    }
  `,
})
export class FieldComponent {
  readonly label = input.required<string>();
  readonly required = input(false);
  readonly hint = input<string | undefined>(undefined);
}
