import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-modal',
  standalone: true,
  template: `
    <div
      class="overlay"
      (click)="close.emit()"
      (keydown.escape)="close.emit()"
      role="dialog"
      aria-modal="true"
      [attr.aria-label]="title()"
    >
      <div
        class="modal"
        [style.width.px]="width()"
        [style.max-width.px]="width()"
        (click)="$event.stopPropagation()"
      >
        <div class="modal__header">
          <h2 class="modal__title">{{ title() }}</h2>
          <button
            class="modal__close"
            (click)="close.emit()"
            type="button"
            aria-label="Schließen"
          >×</button>
        </div>
        <div class="modal__body">
          <ng-content />
        </div>
      </div>
    </div>
  `,
  styles: `
    .overlay {
      position: fixed;
      inset: 0;
      background: rgba(0, 0, 0, 0.6);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1000;
      padding: 1rem;
    }

    .modal {
      background: var(--color-bg-secondary);
      border-radius: var(--radius-modal, 12px);
      padding: 1.5rem;
      width: 100%;
      position: relative;
    }

    .modal__header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 1.25rem;
    }

    .modal__title {
      color: var(--color-text-primary);
      font-size: 1.25rem;
      font-weight: 700;
    }

    .modal__close {
      background: none;
      border: none;
      color: var(--color-text-tertiary);
      font-size: 1.5rem;
      cursor: pointer;
      padding: 0;
      line-height: 1;
      transition: color 0.15s ease;
    }

    .modal__close:hover {
      color: var(--color-text-primary);
    }

    .modal__body {
      color: var(--color-text-secondary);
    }
  `,
})
export class ModalComponent {
  readonly title = input.required<string>();
  readonly width = input(480);
  readonly close = output<void>();
}
