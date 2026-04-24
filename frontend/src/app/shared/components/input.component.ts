import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-input',
  standalone: true,
  template: `
    <input
      type="text"
      [value]="value()"
      [placeholder]="placeholder()"
      [disabled]="disabled()"
      (input)="onInput($event)"
    />
  `,
  styles: `
    input {
      width: 100%;
      padding: 10px 14px;
      background: var(--color-bg-primary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-input, 8px);
      color: var(--color-text-primary);
      font-family: inherit;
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
  `,
})
export class InputComponent {
  readonly value = input<string>('');
  readonly placeholder = input<string>('');
  readonly disabled = input(false);

  readonly valueChange = output<string>();

  onInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.valueChange.emit(target.value);
  }
}
