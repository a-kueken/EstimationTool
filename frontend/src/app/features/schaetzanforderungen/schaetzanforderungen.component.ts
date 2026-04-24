import { Component, computed, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DatePipe } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';
import { ProjektService, Projekt } from '../../core/services/projekt.service';
import {
  SchaetzanforderungService,
  SchaetzanforderungUebersicht,
} from '../../core/services/schaetzanforderung.service';
import { SchaetzanforderungDialogComponent } from './schaetzanforderung-dialog.component';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { CardComponent } from '../../shared/components/card.component';
import { BadgeComponent } from '../../shared/components/badge.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { ModalComponent } from '../../shared/components/modal.component';
import { FieldComponent } from '../../shared/components/field.component';
import { InputComponent } from '../../shared/components/input.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { sortByStatusPriority, getStatusLabel, getStatusColor } from './schaetzanforderungen.utils';

export { sortByStatusPriority, getStatusLabel, getStatusColor } from './schaetzanforderungen.utils';

@Component({
  selector: 'app-schaetzanforderungen',
  standalone: true,
  imports: [
    DatePipe,
    SchaetzanforderungDialogComponent,
    TopbarComponent,
    CardComponent,
    BadgeComponent,
    ButtonComponent,
    ConfirmDialogComponent,
    EmptyStateComponent,
  ],
  template: `
    <app-topbar
      [breadcrumbs]="breadcrumbs()"
      [userName]="userName()"
      (logout)="abmelden()"
    />

    <main class="project-detail">
      <!-- Header Card -->
      @if (projekt()) {
        <app-card>
          <div class="header-card">
            <p class="header-card__kunde">{{ projekt()!.kunde.toUpperCase() }}</p>
            <h1 class="header-card__name">{{ projekt()!.name }}</h1>
            @if (projekt()!.beschreibung) {
              <p class="header-card__beschreibung">{{ projekt()!.beschreibung }}</p>
            }
            <div class="header-card__meta">
              <span class="header-card__datum font-mono">{{ projekt()!.erstelltAm | date:'dd.MM.yyyy' }}</span>
              <span class="header-card__sa-count">{{ liste().length }} Schätzanforderung{{ liste().length !== 1 ? 'en' : '' }}</span>
            </div>
          </div>
        </app-card>
      }

      <!-- SA List Header -->
      <div class="sa-section__header">
        <h2 class="sa-section__title">Schätzanforderungen</h2>
        <app-button variant="primary" (click)="dialogOeffnen('erstellen')">
          + Neue Schätzanforderung
        </app-button>
      </div>

      @if (laedt()) {
        <div class="status-message" role="status" aria-live="polite">Schätzanforderungen werden geladen…</div>
      } @else if (fehler()) {
        <div class="status-message status-message--error" role="alert">{{ fehler() }}</div>
      } @else if (sortierteListe().length === 0) {
        <app-empty-state
          icon="📋"
          title="Keine Schätzanforderungen"
          subtitle="Erstellen Sie eine neue Schätzanforderung für dieses Projekt."
        >
          <app-button variant="primary" (click)="dialogOeffnen('erstellen')">
            + Neue Schätzanforderung
          </app-button>
        </app-empty-state>
      } @else {
        <div class="sa-list" role="list">
          @for (sa of sortierteListe(); track sa.id) {
            <div class="sa-row" role="listitem">
              <div class="sa-row__info">
                <h3 class="sa-row__name">{{ sa.bezeichnung }}</h3>
                <span class="sa-row__datum font-mono">{{ sa.erstelltAm | date:'dd.MM.yyyy HH:mm' }}</span>
              </div>
              <div class="sa-row__actions">
                <app-badge [status]="statusLabel(sa.status)" [small]="true" />
                <app-button variant="teal" size="sm" (click)="zumDetail(sa)">
                  Öffnen
                </app-button>
                <button
                  class="sa-row__delete"
                  (click)="loeschenAnfragen(sa)"
                  type="button"
                  [attr.aria-label]="'Schätzanforderung ' + sa.bezeichnung + ' löschen'"
                  title="Löschen"
                >🗑️</button>
              </div>
            </div>
          }
        </div>
      }
    </main>

    @if (dialogSichtbar()) {
      <app-schaetzanforderung-dialog
        [modus]="dialogModus()"
        [bezeichnung]="dialogBezeichnung()"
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
    .project-detail {
      max-width: 960px;
      margin: 0 auto;
      padding: 2rem;
    }

    .header-card__kunde {
      color: var(--color-teal);
      font-size: 0.75rem;
      font-weight: 600;
      letter-spacing: 0.05em;
      text-transform: uppercase;
      margin-bottom: 0.25rem;
    }

    .header-card__name {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 0.5rem;
    }

    .header-card__beschreibung {
      color: var(--color-text-secondary);
      font-size: 0.875rem;
      line-height: 1.5;
      margin-bottom: 0.75rem;
    }

    .header-card__meta {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .header-card__datum {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
    }

    .header-card__sa-count {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
    }

    .sa-section__header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 2rem;
      margin-bottom: 1rem;
    }

    .sa-section__title {
      color: var(--color-text-primary);
      font-size: 1.125rem;
      font-weight: 600;
    }

    .status-message {
      color: var(--color-text-secondary);
      text-align: center;
      padding: 3rem 1rem;
      font-size: 0.95rem;
    }

    .status-message--error {
      color: var(--color-red);
    }

    .sa-list {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }

    .sa-row {
      display: flex;
      align-items: center;
      justify-content: space-between;
      background: var(--color-bg-secondary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-card, 10px);
      padding: 1rem 1.25rem;
      transition: border-color 0.15s ease;
    }

    .sa-row:hover {
      border-color: var(--color-border-hover);
    }

    .sa-row__info {
      flex: 1;
      min-width: 0;
    }

    .sa-row__name {
      color: var(--color-text-primary);
      font-size: 0.9375rem;
      font-weight: 600;
      margin-bottom: 0.125rem;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .sa-row__datum {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
    }

    .sa-row__actions {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      margin-left: 1rem;
      flex-shrink: 0;
    }

    .sa-row__delete {
      background: transparent;
      border: none;
      font-size: 0.875rem;
      cursor: pointer;
      padding: 4px 6px;
      border-radius: 4px;
      line-height: 1;
      transition: background-color 0.15s ease;
    }

    .sa-row__delete:hover {
      background: rgba(255, 35, 47, 0.12);
    }
  `,
})
export class SchaetzanforderungenComponent implements OnInit {
  private readonly saService = inject(SchaetzanforderungService);
  private readonly projektService = inject(ProjektService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly projektId = signal('');
  readonly projekt = signal<Projekt | null>(null);
  readonly liste = signal<SchaetzanforderungUebersicht[]>([]);
  readonly laedt = signal(false);
  readonly fehler = signal<string | null>(null);

  // Sorted list
  readonly sortierteListe = computed(() => sortByStatusPriority(this.liste()));

  // Breadcrumbs
  readonly breadcrumbs = computed(() => {
    const p = this.projekt();
    return [
      { label: 'Projekte', route: ['/projekte'] },
      { label: p?.name ?? this.projektId() },
    ];
  });

  readonly userName = computed(() => this.authService.aktuellerBenutzer()?.email);

  // Dialog
  readonly dialogSichtbar = signal(false);
  readonly dialogModus = signal<'erstellen' | 'bearbeiten'>('erstellen');
  readonly dialogBezeichnung = signal('');
  private bearbeitenId = '';

  // Löschen
  readonly loeschenSichtbar = signal(false);
  private zuLoeschendeId = '';
  readonly loeschenNachricht = signal('');

  ngOnInit(): void {
    this.projektId.set(this.route.snapshot.paramMap.get('projektId') ?? '');
    this.projektLaden();
    this.laden();
  }

  projektLaden(): void {
    this.projektService.alleAbfragen().subscribe({
      next: (projekte) => {
        const found = projekte.find(p => p.id === this.projektId());
        if (found) {
          this.projekt.set(found);
        }
      },
    });
  }

  laden(): void {
    this.laedt.set(true);
    this.fehler.set(null);
    this.saService.auflisten(this.projektId()).subscribe({
      next: (liste) => { this.liste.set(liste); this.laedt.set(false); },
      error: () => { this.fehler.set('Schätzanforderungen konnten nicht geladen werden.'); this.laedt.set(false); },
    });
  }

  statusLabel(status: string): string {
    return getStatusLabel(status);
  }

  zumDetail(sa: SchaetzanforderungUebersicht): void {
    this.router.navigate(['/schaetzanforderungen', sa.id]);
  }

  zurueck(): void {
    this.router.navigate(['/projekte']);
  }

  abmelden(): void {
    this.authService.abmelden().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login']),
    });
  }

  // Dialog
  dialogOeffnen(modus: 'erstellen' | 'bearbeiten', sa?: SchaetzanforderungUebersicht): void {
    this.dialogModus.set(modus);
    this.dialogBezeichnung.set(sa?.bezeichnung ?? '');
    this.bearbeitenId = sa?.id ?? '';
    this.dialogSichtbar.set(true);
  }

  dialogSchliessen(): void { this.dialogSichtbar.set(false); }

  onSpeichern(bezeichnung: string): void {
    if (this.dialogModus() === 'erstellen') {
      this.saService.erstellen(this.projektId(), bezeichnung).subscribe({
        next: () => { this.dialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Schätzanforderung konnte nicht erstellt werden.'); this.dialogSchliessen(); },
      });
    } else {
      this.saService.bearbeiten(this.bearbeitenId, bezeichnung).subscribe({
        next: () => { this.dialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Schätzanforderung konnte nicht bearbeitet werden.'); this.dialogSchliessen(); },
      });
    }
  }

  // Löschen
  loeschenAnfragen(sa: SchaetzanforderungUebersicht): void {
    this.zuLoeschendeId = sa.id;
    this.loeschenNachricht.set(`Die Schätzanforderung "${sa.bezeichnung}" und alle zugehörigen Daten werden unwiderruflich gelöscht.`);
    this.loeschenSichtbar.set(true);
  }

  loeschenAbbrechen(): void { this.loeschenSichtbar.set(false); }

  onLoeschenBestaetigt(): void {
    this.saService.loeschen(this.zuLoeschendeId).subscribe({
      next: () => { this.loeschenAbbrechen(); this.laden(); },
      error: () => { this.fehler.set('Schätzanforderung konnte nicht gelöscht werden.'); this.loeschenAbbrechen(); },
    });
  }
}
