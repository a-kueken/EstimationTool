import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-textarea',
  standalone: true,
  template: `
    <textarea
      [value]="value()"
      [placeholder]="placeholder()"
      [disabled]="disabled()"
      [rows]="rows()"
      (input)="onInput($event)"
    ></textarea>
  `,
  styles: `
    textarea {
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
      resize: vertical;
      transition: border-color 0.15s ease;
    }

    textarea::placeholder {
      color: var(--color-text-tertiary);
    }

    textarea:focus {
      border-color: var(--color-orange);
    }

    textarea:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  `,
})
export class TextareaComponent {
  readonly value = input<string>('');
  readonly placeholder = input<string>('');
  readonly disabled = input(false);
  readonly rows = input(3);

  readonly valueChange = output<string>();

  onInput(event: Event): void {
    const target = event.target as HTMLTextAreaElement;
    this.valueChange.emit(target.value);
  }
}
