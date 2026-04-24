import { Component, inject, input, output, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Projekt, ProjektFormData } from '../../core/services/projekt.service';
import { ModalComponent } from '../../shared/components/modal.component';
import { FieldComponent } from '../../shared/components/field.component';
import { InputComponent } from '../../shared/components/input.component';
import { TextareaComponent } from '../../shared/components/textarea.component';
import { ButtonComponent } from '../../shared/components/button.component';

@Component({
  selector: 'app-projekt-dialog',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    ModalComponent,
    FieldComponent,
    InputComponent,
    TextareaComponent,
    ButtonComponent,
  ],
  template: `
    <app-modal
      [title]="modus() === 'erstellen' ? 'Neues Projekt' : 'Projekt bearbeiten'"
      (close)="schliessen.emit()"
    >
      <form [formGroup]="form" (ngSubmit)="onSubmit()" class="dialog-form">
        <app-field label="Projektname" [required]="true">
          <app-input
            [value]="form.controls.name.value"
            placeholder="Projektname"
            (valueChange)="form.controls.name.setValue($event)"
          />
          @if (form.controls.name.invalid && form.controls.name.touched) {
            <span class="field-error" role="alert">Name ist erforderlich.</span>
          }
        </app-field>

        <app-field label="Kunde" [required]="true">
          <app-input
            [value]="form.controls.kunde.value"
            placeholder="Kundenname"
            (valueChange)="form.controls.kunde.setValue($event)"
          />
          @if (form.controls.kunde.invalid && form.controls.kunde.touched) {
            <span class="field-error" role="alert">Kunde ist erforderlich.</span>
          }
        </app-field>

        <app-field label="Beschreibung">
          <app-textarea
            [value]="form.controls.beschreibung.value"
            placeholder="Optionale Beschreibung"
            [rows]="3"
            (valueChange)="form.controls.beschreibung.setValue($event)"
          />
        </app-field>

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
    .dialog-form {
      display: flex;
      flex-direction: column;
      gap: 1.25rem;
    }

    .field-error {
      display: block;
      color: var(--color-red);
      font-size: 0.75rem;
      margin-top: 4px;
    }

    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 0.5rem;
    }
  `,
})
export class ProjektDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly modus = input<'erstellen' | 'bearbeiten'>('erstellen');
  readonly projekt = input<Projekt | null>(null);

  readonly speichern = output<ProjektFormData>();
  readonly schliessen = output();

  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required]],
    beschreibung: [''],
    kunde: ['', [Validators.required]],
  });

  ngOnInit(): void {
    const p = this.projekt();
    if (p && this.modus() === 'bearbeiten') {
      this.form.patchValue({
        name: p.name,
        beschreibung: p.beschreibung,
        kunde: p.kunde,
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.speichern.emit(this.form.getRawValue());
  }
}
