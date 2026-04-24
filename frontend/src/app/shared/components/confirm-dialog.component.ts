import { Component, input, output } from '@angular/core';
import { ModalComponent } from './modal.component';
import { ButtonComponent } from './button.component';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [ModalComponent, ButtonComponent],
  template: `
    <app-modal [title]="'Bestätigung'" (close)="cancel.emit()">
      <p class="confirm__message">{{ message() }}</p>
      <div class="confirm__actions">
        <app-button variant="secondary" (click)="cancel.emit()">
          Abbrechen
        </app-button>
        <app-button [variant]="danger() ? 'danger' : 'primary'" (click)="confirm.emit()">
          Bestätigen
        </app-button>
      </div>
    </app-modal>
  `,
  styles: `
    .confirm__message {
      color: var(--color-text-secondary);
      font-size: 0.9rem;
      line-height: 1.5;
      margin-bottom: 1.5rem;
    }

    .confirm__actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
    }
  `,
})
export class ConfirmDialogComponent {
  readonly message = input.required<string>();
  readonly danger = input(false);
  readonly confirm = output<void>();
  readonly cancel = output<void>();
}
