import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-bestaetigungsdialog',
  standalone: true,
  template: `
    <div class="overlay" (click)="abbrechen.emit()" (keydown.escape)="abbrechen.emit()" role="dialog" aria-modal="true" [attr.aria-label]="titel()">
      <div class="dialog" (click)="$event.stopPropagation()">
        <h2 class="dialog-title">{{ titel() }}</h2>
        <p class="dialog-text">{{ nachricht() }}</p>
        <div class="dialog-actions">
          <button class="btn btn-cancel" (click)="abbrechen.emit()" type="button">Abbrechen</button>
          <button class="btn btn-confirm" (click)="bestaetigen.emit()" type="button" autofocus>{{ bestaetigungsText() }}</button>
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

    .dialog {
      background-color: var(--color-bg-secondary);
      border-radius: 12px;
      padding: 2rem;
      width: 100%;
      max-width: 420px;
    }

    .dialog-title {
      color: var(--color-text-primary);
      font-size: 1.25rem;
      font-weight: 700;
      margin-bottom: 0.75rem;
    }

    .dialog-text {
      color: var(--color-text-secondary);
      font-size: 0.9rem;
      line-height: 1.5;
      margin-bottom: 1.5rem;
    }

    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
    }

    .btn {
      padding: 0.6rem 1.25rem;
      border: none;
      border-radius: 8px;
      font-size: 0.9rem;
      font-weight: 600;
      cursor: pointer;
      transition: opacity 0.2s;
    }

    .btn:hover {
      opacity: 0.9;
    }

    .btn-cancel {
      background-color: transparent;
      color: var(--color-text-secondary);
      border: 1px solid rgba(176, 190, 197, 0.2);
    }

    .btn-cancel:hover {
      background-color: rgba(176, 190, 197, 0.08);
    }

    .btn-confirm {
      background-color: var(--color-red);
      color: #fff;
    }
  `,
})
export class BestaetigungsdialogComponent {
  readonly titel = input('Löschen bestätigen');
  readonly nachricht = input('Sind Sie sicher? Diese Aktion kann nicht rückgängig gemacht werden.');
  readonly bestaetigungsText = input('Löschen');

  readonly bestaetigen = output();
  readonly abbrechen = output();
}
