import { Component, inject, input, output, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ModalComponent } from '../../shared/components/modal.component';
import { FieldComponent } from '../../shared/components/field.component';
import { InputComponent } from '../../shared/components/input.component';
import { ButtonComponent } from '../../shared/components/button.component';

@Component({
  selector: 'app-schaetzanforderung-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent, FieldComponent, InputComponent, ButtonComponent],
  template: `
    <app-modal
      [title]="modus() === 'erstellen' ? 'Neue Schätzanforderung' : 'Schätzanforderung bearbeiten'"
      (close)="schliessen.emit()"
    >
      <form [formGroup]="form" (ngSubmit)="onSubmit()" aria-label="Schätzanforderungsformular">
        <app-field label="Bezeichnung" [required]="true">
          <input
            type="text"
            formControlName="bezeichnung"
            placeholder="Bezeichnung eingeben"
            class="dialog-input"
            [attr.aria-invalid]="form.controls.bezeichnung.invalid && form.controls.bezeichnung.touched"
            aria-describedby="bezeichnung-error"
            autofocus
          />
        </app-field>
        @if (form.controls.bezeichnung.invalid && form.controls.bezeichnung.touched) {
          <span id="bezeichnung-error" class="field-error" role="alert">Bezeichnung ist erforderlich.</span>
        }

        <div class="dialog-actions">
          <app-button variant="secondary" (click)="schliessen.emit()">
            Abbrechen
          </app-button>
          <app-button variant="primary" (click)="onSubmit()">
            Speichern
          </app-button>
        </div>
      </form>
    </app-modal>
  `,
  styles: `
    .dialog-input {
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

    .dialog-input::placeholder {
      color: var(--color-text-tertiary);
    }

    .dialog-input:focus {
      border-color: var(--color-orange);
    }

    .dialog-input[aria-invalid='true'] {
      border-color: var(--color-red);
    }

    .field-error {
      display: block;
      color: var(--color-red);
      font-size: 0.8rem;
      margin-top: 0.3rem;
    }

    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.5rem;
    }
  `,
})
export class SchaetzanforderungDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly modus = input<'erstellen' | 'bearbeiten'>('erstellen');
  readonly bezeichnung = input('');

  readonly speichern = output<string>();
  readonly schliessen = output();

  readonly form = this.fb.nonNullable.group({
    bezeichnung: ['', [Validators.required]],
  });

  ngOnInit(): void {
    if (this.modus() === 'bearbeiten') {
      this.form.patchValue({ bezeichnung: this.bezeichnung() });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.speichern.emit(this.form.getRawValue().bezeichnung);
  }
}
