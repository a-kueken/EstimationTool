import { Component, inject, output } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ModalComponent } from '../../shared/components/modal.component';
import { FieldComponent } from '../../shared/components/field.component';
import { InputComponent } from '../../shared/components/input.component';
import { ButtonComponent } from '../../shared/components/button.component';

@Component({
  selector: 'app-schaetzer-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent, FieldComponent, InputComponent, ButtonComponent],
  template: `
    <app-modal title="Schätzer hinzufügen" (close)="schliessen.emit()">
      <form [formGroup]="form" (ngSubmit)="onSubmit()" aria-label="Schätzer-Formular">
        <app-field label="E-Mail-Adresse" [required]="true">
          <app-input
            [value]="form.controls.email.value"
            placeholder="schaetzer@beispiel.de"
            (valueChange)="form.controls.email.setValue($event)"
          />
        </app-field>
        @if (form.controls.email.invalid && form.controls.email.touched) {
          <span class="field-error" role="alert">Gültige E-Mail-Adresse erforderlich.</span>
        }

        <div class="dialog-actions">
          <app-button variant="secondary" (click)="schliessen.emit()">
            Abbrechen
          </app-button>
          <app-button variant="primary" (click)="onSubmit()">
            Hinzufügen
          </app-button>
        </div>
      </form>
    </app-modal>
  `,
  styles: `
    .field-error {
      display: block;
      color: var(--color-red);
      font-size: 0.75rem;
      margin-top: 0.25rem;
    }
    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.5rem;
    }
  `,
})
export class SchaetzerDialogComponent {
  private readonly fb = inject(FormBuilder);

  readonly speichern = output<string>();
  readonly schliessen = output();

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
  });

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.speichern.emit(this.form.getRawValue().email);
  }
}
