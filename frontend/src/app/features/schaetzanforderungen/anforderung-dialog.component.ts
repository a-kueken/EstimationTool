import { Component, inject, input, output, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { AnforderungFormData } from '../../core/services/schaetzanforderung.service';
import { ModalComponent } from '../../shared/components/modal.component';
import { FieldComponent } from '../../shared/components/field.component';
import { InputComponent } from '../../shared/components/input.component';
import { TextareaComponent } from '../../shared/components/textarea.component';
import { ButtonComponent } from '../../shared/components/button.component';

@Component({
  selector: 'app-anforderung-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, ModalComponent, FieldComponent, InputComponent, TextareaComponent, ButtonComponent],
  template: `
    <app-modal
      [title]="modus() === 'erstellen' ? 'Neue Anforderung' : 'Anforderung bearbeiten'"
      (close)="schliessen.emit()"
    >
      <form [formGroup]="form" (ngSubmit)="onSubmit()" aria-label="Anforderungsformular">
        <app-field label="Bezeichnung" [required]="true">
          <app-input
            [value]="form.controls.bezeichnung.value"
            placeholder="Anforderungsbezeichnung"
            (valueChange)="form.controls.bezeichnung.setValue($event)"
          />
        </app-field>

        <div class="spacer"></div>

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
    .spacer { height: 1rem; }
    .dialog-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.5rem;
    }
  `,
})
export class AnforderungDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);

  readonly modus = input<'erstellen' | 'bearbeiten'>('erstellen');
  readonly initialBezeichnung = input('');
  readonly initialBeschreibung = input('');
  readonly reihenfolge = input(0);

  readonly speichern = output<AnforderungFormData>();
  readonly schliessen = output();

  readonly form = this.fb.nonNullable.group({
    bezeichnung: ['', [Validators.required]],
    beschreibung: [''],
  });

  ngOnInit(): void {
    if (this.modus() === 'bearbeiten') {
      this.form.patchValue({
        bezeichnung: this.initialBezeichnung(),
        beschreibung: this.initialBeschreibung(),
      });
    }
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    this.speichern.emit({
      bezeichnung: raw.bezeichnung,
      beschreibung: raw.beschreibung,
      reihenfolge: this.reihenfolge(),
    });
  }
}
