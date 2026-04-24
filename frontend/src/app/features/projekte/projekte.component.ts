import { Component, computed, inject, signal, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';
import { ProjektService, Projekt, ProjektFormData } from '../../core/services/projekt.service';
import { ProjektDialogComponent } from './projekt-dialog.component';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { CardComponent } from '../../shared/components/card.component';
import { BadgeComponent } from '../../shared/components/badge.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { truncateDescription } from './projekte.utils';

export { truncateDescription } from './projekte.utils';

@Component({
  selector: 'app-projekte',
  standalone: true,
  imports: [
    DatePipe,
    ProjektDialogComponent,
    TopbarComponent,
    CardComponent,
    BadgeComponent,
    ButtonComponent,
    EmptyStateComponent,
    ConfirmDialogComponent,
  ],
  template: `
    <app-topbar
      [breadcrumbs]="[{ label: 'Projekte' }]"
      [userName]="userName()"
      (logout)="abmelden()"
    />

    <main class="dashboard">
      <div class="dashboard__header">
        <div>
          <h1 class="dashboard__title">Meine Projekte</h1>
          <p class="dashboard__subtitle">{{ projektSubtitle() }}</p>
        </div>
        <app-button variant="primary" (click)="dialogOeffnen('erstellen')">
          + Neues Projekt
        </app-button>
      </div>

      @if (laedt()) {
        <div class="dashboard__status" role="status" aria-live="polite">Projekte werden geladen…</div>
      } @else if (fehler()) {
        <div class="dashboard__status dashboard__status--error" role="alert">{{ fehler() }}</div>
      } @else if (projekte().length === 0) {
        <app-empty-state
          icon="📁"
          title="Keine Projekte vorhanden"
          subtitle="Erstellen Sie Ihr erstes Projekt, um loszulegen."
        >
          <app-button variant="primary" (click)="dialogOeffnen('erstellen')">
            + Neues Projekt
          </app-button>
        </app-empty-state>
      } @else {
        <div class="dashboard__grid">
          @for (projekt of projekte(); track projekt.id) {
            <app-card [clickable]="true" (cardClick)="zumProjekt(projekt)">
              <div class="projekt-card">
                <h3 class="projekt-card__name">{{ projekt.name }}</h3>
                <p class="projekt-card__kunde">{{ projekt.kunde }}</p>
                <p class="projekt-card__datum font-mono">{{ projekt.erstelltAm | date:'dd.MM.yyyy' }}</p>
                @if (projekt.beschreibung) {
                  <p class="projekt-card__beschreibung">{{ truncate(projekt.beschreibung) }}</p>
                }
                <div class="projekt-card__footer">
                  <div class="projekt-card__actions" (click)="$event.stopPropagation()">
                    <button
                      class="projekt-card__action-btn"
                      (click)="dialogOeffnen('bearbeiten', projekt)"
                      type="button"
                      [attr.aria-label]="'Projekt ' + projekt.name + ' bearbeiten'"
                    >✏️</button>
                    <button
                      class="projekt-card__action-btn projekt-card__action-btn--delete"
                      (click)="loeschenAnfragen(projekt)"
                      type="button"
                      [attr.aria-label]="'Projekt ' + projekt.name + ' löschen'"
                    >🗑️</button>
                  </div>
                </div>
              </div>
            </app-card>
          }

          <!-- Dashed "Neues Projekt" tile -->
          <div
            class="dashboard__new-tile"
            (click)="dialogOeffnen('erstellen')"
            (keydown.enter)="dialogOeffnen('erstellen')"
            tabindex="0"
            role="button"
            aria-label="Neues Projekt erstellen"
          >
            <span class="dashboard__new-tile-icon">+</span>
            <span class="dashboard__new-tile-label">Neues Projekt</span>
          </div>
        </div>
      }
    </main>

    @if (dialogSichtbar()) {
      <app-projekt-dialog
        [modus]="dialogModus()"
        [projekt]="dialogProjekt()"
        (speichern)="onSpeichern($event)"
        (schliessen)="dialogSchliessen()"
      />
    }

    @if (loeschenSichtbar()) {
      <app-confirm-dialog
        [message]="loeschenNachricht()"
        [danger]="true"
        (confirm)="onLoeschenBestaetigt()"
        (cancel)="loeschenAbbrechen()"
      />
    }
  `,
  styles: `
    .dashboard {
      max-width: 1200px;
      margin: 0 auto;
      padding: 2rem;
    }

    .dashboard__header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 2rem;
    }

    .dashboard__title {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 0.25rem;
    }

    .dashboard__subtitle {
      color: var(--color-text-tertiary);
      font-size: 0.875rem;
    }

    .dashboard__status {
      color: var(--color-text-secondary);
      text-align: center;
      padding: 3rem 1rem;
      font-size: 0.95rem;
    }

    .dashboard__status--error {
      color: var(--color-red);
    }

    .dashboard__grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 1rem;
    }

    .projekt-card__name {
      color: var(--color-text-primary);
      font-size: 1rem;
      font-weight: 600;
      margin-bottom: 0.25rem;
    }

    .projekt-card__kunde {
      color: var(--color-teal);
      font-size: 0.8125rem;
      margin-bottom: 0.25rem;
    }

    .projekt-card__datum {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      margin-bottom: 0.5rem;
    }

    .projekt-card__beschreibung {
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      line-height: 1.4;
      margin-bottom: 0.75rem;
    }

    .projekt-card__footer {
      display: flex;
      align-items: center;
      justify-content: flex-end;
      gap: 0.5rem;
    }

    .projekt-card__actions {
      display: flex;
      gap: 0.25rem;
    }

    .projekt-card__action-btn {
      background: transparent;
      border: none;
      font-size: 0.875rem;
      cursor: pointer;
      padding: 4px 6px;
      border-radius: 4px;
      line-height: 1;
      transition: background-color 0.15s ease;
    }

    .projekt-card__action-btn:hover {
      background: rgba(255, 255, 255, 0.05);
    }

    .projekt-card__action-btn--delete:hover {
      background: rgba(255, 35, 47, 0.12);
    }

    .dashboard__new-tile {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 0.5rem;
      min-height: 160px;
      border: 2px dashed var(--color-border);
      border-radius: var(--radius-card, 10px);
      cursor: pointer;
      transition: border-color 0.15s ease;
    }

    .dashboard__new-tile:hover,
    .dashboard__new-tile:focus-visible {
      border-color: var(--color-border-hover);
    }

    .dashboard__new-tile:focus-visible {
      outline: 2px solid var(--color-orange);
      outline-offset: 2px;
    }

    .dashboard__new-tile-icon {
      font-size: 2rem;
      color: var(--color-text-tertiary);
    }

    .dashboard__new-tile-label {
      color: var(--color-text-tertiary);
      font-size: 0.875rem;
    }
  `,
})
export class ProjekteComponent implements OnInit {
  private readonly projektService = inject(ProjektService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly projekte = signal<Projekt[]>([]);
  readonly laedt = signal(false);
  readonly fehler = signal<string | null>(null);

  // Dialog state
  readonly dialogSichtbar = signal(false);
  readonly dialogModus = signal<'erstellen' | 'bearbeiten'>('erstellen');
  readonly dialogProjekt = signal<Projekt | null>(null);

  // Delete confirmation state
  readonly loeschenSichtbar = signal(false);
  readonly zuLoeschendesProjekt = signal<Projekt | null>(null);
  readonly loeschenNachricht = computed(() => {
    const p = this.zuLoeschendesProjekt();
    return p
      ? `Das Projekt "${p.name}" und alle zugehörigen Schätzanforderungen werden unwiderruflich gelöscht.`
      : '';
  });

  readonly userName = computed(() => this.authService.aktuellerBenutzer()?.email);

  readonly projektSubtitle = computed(() => {
    const count = this.projekte().length;
    return `${count} Projekt${count !== 1 ? 'e' : ''}`;
  });

  ngOnInit(): void {
    this.projekteLaden();
  }

  truncate(text: string): string {
    return truncateDescription(text, 95);
  }

  projekteLaden(): void {
    this.laedt.set(true);
    this.fehler.set(null);
    this.projektService.alleAbfragen().subscribe({
      next: (projekte) => {
        this.projekte.set(projekte);
        this.laedt.set(false);
      },
      error: () => {
        this.fehler.set('Projekte konnten nicht geladen werden.');
        this.laedt.set(false);
      },
    });
  }

  dialogOeffnen(modus: 'erstellen' | 'bearbeiten', projekt?: Projekt): void {
    this.dialogModus.set(modus);
    this.dialogProjekt.set(projekt ?? null);
    this.dialogSichtbar.set(true);
  }

  dialogSchliessen(): void {
    this.dialogSichtbar.set(false);
    this.dialogProjekt.set(null);
  }

  onSpeichern(formData: ProjektFormData): void {
    const modus = this.dialogModus();
    const projekt = this.dialogProjekt();

    if (modus === 'erstellen') {
      this.projektService.erstellen(formData).subscribe({
        next: () => {
          this.dialogSchliessen();
          this.projekteLaden();
        },
        error: () => {
          this.fehler.set('Projekt konnte nicht erstellt werden.');
          this.dialogSchliessen();
        },
      });
    } else if (projekt) {
      this.projektService.bearbeiten(projekt.id, formData).subscribe({
        next: () => {
          this.dialogSchliessen();
          this.projekteLaden();
        },
        error: () => {
          this.fehler.set('Projekt konnte nicht bearbeitet werden.');
          this.dialogSchliessen();
        },
      });
    }
  }

  loeschenAnfragen(projekt: Projekt): void {
    this.zuLoeschendesProjekt.set(projekt);
    this.loeschenSichtbar.set(true);
  }

  loeschenAbbrechen(): void {
    this.loeschenSichtbar.set(false);
    this.zuLoeschendesProjekt.set(null);
  }

  onLoeschenBestaetigt(): void {
    const projekt = this.zuLoeschendesProjekt();
    if (!projekt) return;

    this.projektService.loeschen(projekt.id).subscribe({
      next: () => {
        this.loeschenAbbrechen();
        this.projekteLaden();
      },
      error: () => {
        this.fehler.set('Projekt konnte nicht gelöscht werden.');
        this.loeschenAbbrechen();
      },
    });
  }

  abmelden(): void {
    this.authService.abmelden().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login']),
    });
  }

  zumProjekt(projekt: Projekt): void {
    this.router.navigate(['/projekte', projekt.id, 'schaetzanforderungen']);
  }
}
