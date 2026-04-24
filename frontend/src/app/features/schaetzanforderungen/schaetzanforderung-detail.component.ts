import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DecimalPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { ProjektService, Projekt } from '../../core/services/projekt.service';
import {
  SchaetzanforderungService,
  SchaetzanforderungDetail,
  GruppeDetail,
  AnforderungDetail,
  GruppeFormData,
  AnforderungFormData,
  SchaetzerStatusInfo,
  KonsolidierungErgebnis,
  AnforderungKonsolidierung,
} from '../../core/services/schaetzanforderung.service';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { TabsComponent } from '../../shared/components/tabs.component';
import { CardComponent } from '../../shared/components/card.component';
import { BadgeComponent } from '../../shared/components/badge.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { ProgressBarComponent } from '../../shared/components/progress-bar.component';
import { BannerComponent } from '../../shared/components/banner.component';
import { ModalComponent } from '../../shared/components/modal.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { EmptyStateComponent } from '../../shared/components/empty-state.component';
import { GruppeDialogComponent } from './gruppe-dialog.component';
import { AnforderungDialogComponent } from './anforderung-dialog.component';
import { SchaetzerDialogComponent } from './schaetzer-dialog.component';
import {
  getActionButtons,
  isStartButtonEnabled,
  berechneSchaetzerZusammenfassung,
} from './schaetzanforderung-detail.utils';
import { getStatusLabel } from './schaetzanforderungen.utils';

@Component({
  selector: 'app-schaetzanforderung-detail',
  standalone: true,
  imports: [
    DecimalPipe,
    DatePipe,
    FormsModule,
    TopbarComponent,
    TabsComponent,
    CardComponent,
    BadgeComponent,
    ButtonComponent,
    ProgressBarComponent,
    BannerComponent,
    EmptyStateComponent,
    ConfirmDialogComponent,
    GruppeDialogComponent,
    AnforderungDialogComponent,
    SchaetzerDialogComponent,
  ],
  template: `
    <app-topbar
      [breadcrumbs]="breadcrumbs()"
      [userName]="userName()"
      (logout)="abmelden()"
    />

    <main class="detail-page">
      @if (laedt()) {
        <div class="status-message" role="status" aria-live="polite">Wird geladen…</div>
      } @else if (fehler()) {
        <div class="status-message status-message--error" role="alert">{{ fehler() }}</div>
      } @else if (detail(); as d) {
        <!-- Header -->
        <div class="detail-header">
          <div class="detail-header__info">
            <div class="detail-header__title-row">
              <h1 class="detail-header__name">{{ d.bezeichnung }}</h1>
              <app-badge [status]="statusLabel(d.status)" />
            </div>
            <span class="detail-header__date font-mono">Erstellt am {{ d.erstelltAm | date:'dd.MM.yyyy' }}</span>
          </div>
          <div class="detail-header__actions">
            @if (d.status === 'NEU') {
              <app-button
                variant="primary"
                [disabled]="!kannStarten()"
                (click)="schaetzungStarten()"
              >
                Schätzung starten
              </app-button>
            }
            @if (d.status === 'IN_SCHAETZUNG') {
              <app-button variant="amber" (click)="manuellAbschliessenAnfragen()">
                Schätzung beenden
              </app-button>
              <app-button variant="teal" (click)="schaetzerAnsichtOeffnen()">
                Schätzer-Ansicht
              </app-button>
            }
            @if (d.status === 'GESCHAETZT') {
              <app-button variant="lime" (click)="konsolidierungOeffnen()">
                Konsolidierung starten
              </app-button>
            }
            @if (d.status === 'ABGESCHLOSSEN') {
              <app-button variant="primary" (click)="exportieren()">
                Excel-Export
              </app-button>
              <app-button variant="teal" (click)="konsolidierungOeffnen()">
                Ergebnis anzeigen
              </app-button>
            }
          </div>
        </div>

        <!-- Tabs -->
        <app-tabs
          [tabs]="verfuegbareTabs()"
          [activeTab]="aktiverTab()"
          (tabChange)="aktiverTab.set($event)"
        />

        <div class="tab-content">
          <!-- Tab: Anforderungen -->
          @if (aktiverTab() === 'anforderungen') {
            @if (d.gruppen.length === 0) {
              <app-empty-state
                icon="📋"
                title="Keine Anforderungsgruppen"
                subtitle="Erstellen Sie eine Gruppe, um Anforderungen hinzuzufügen."
              >
                @if (d.status === 'NEU') {
                  <app-button variant="primary" (click)="gruppeDialogOeffnen('erstellen')">
                    + Gruppe erstellen
                  </app-button>
                }
              </app-empty-state>
            } @else {
              @if (d.status === 'NEU') {
                <div class="tab-actions">
                  <app-button variant="primary" (click)="gruppeDialogOeffnen('erstellen')">
                    + Gruppe
                  </app-button>
                </div>
              }
              @for (gruppe of d.gruppen; track gruppe.id) {
                <app-card>
                  <div class="gruppe-section">
                    <div class="gruppe-section__header" (click)="toggleGruppe(gruppe.id)">
                      <div class="gruppe-section__info">
                        <div class="gruppe-section__title-row">
                          <span class="gruppe-section__toggle">{{ istGruppeOffen(gruppe.id) ? '▾' : '▸' }}</span>
                          <h3 class="gruppe-section__name">{{ gruppe.bezeichnung }}</h3>
                          <span class="gruppe-section__count">{{ gruppe.anforderungen.length }} Anforderung{{ gruppe.anforderungen.length !== 1 ? 'en' : '' }}</span>
                        </div>
                        @if (gruppe.beschreibung) {
                          <p class="gruppe-section__beschreibung">{{ gruppe.beschreibung }}</p>
                        }
                      </div>
                      @if (d.status === 'NEU') {
                        <div class="gruppe-section__actions" (click)="$event.stopPropagation()">
                          <app-button variant="ghost" size="sm" (click)="gruppeDialogOeffnen('bearbeiten', gruppe)">✏️</app-button>
                          <app-button variant="ghost" size="sm" (click)="gruppeLoeschenAnfragen(gruppe)">🗑️</app-button>
                          <app-button variant="teal" size="sm" (click)="anforderungDialogOeffnen('erstellen', gruppe.id)">+ Anforderung</app-button>
                        </div>
                      }
                    </div>
                    @if (istGruppeOffen(gruppe.id)) {
                      @if (gruppe.anforderungen.length === 0) {
                        <p class="empty-hint">Keine Anforderungen in dieser Gruppe.</p>
                      } @else {
                        <div class="anforderung-list" role="list">
                          @for (anf of gruppe.anforderungen; track anf.id) {
                            <div class="anforderung-item" role="listitem">
                              <div class="anforderung-item__info">
                                <span class="anforderung-item__name">{{ anf.bezeichnung }}</span>
                                @if (anf.beschreibung) {
                                  <span class="anforderung-item__beschreibung">{{ anf.beschreibung }}</span>
                                }
                              </div>
                              @if (d.status === 'NEU') {
                                <div class="anforderung-item__actions">
                                  <app-button variant="ghost" size="sm" (click)="anforderungDialogOeffnen('bearbeiten', gruppe.id, anf)">✏️</app-button>
                                  <app-button variant="ghost" size="sm" (click)="anforderungLoeschenAnfragen(anf)">🗑️</app-button>
                                </div>
                              }
                            </div>
                          }
                        </div>
                      }
                    }
                  </div>
                </app-card>
              }
            }
          }

          <!-- Tab: Schätzer -->
          @if (aktiverTab() === 'schaetzer') {
            @if (d.status === 'NEU') {
              <app-banner type="info">
                Fügen Sie Schätzer per E-Mail-Adresse hinzu. Diese erhalten nach dem Start der Schätzung Zugang zur Schätzdurchführung.
              </app-banner>
              <div class="schaetzer-neu">
                @if (d.schaetzerEmails.length === 0) {
                  <p class="empty-hint">Noch keine Schätzer hinzugefügt.</p>
                } @else {
                  <div class="email-list">
                    @for (email of d.schaetzerEmails; track email) {
                      <span class="email-chip">{{ email }}</span>
                    }
                  </div>
                }
                <app-button variant="primary" (click)="schaetzerDialogOeffnen()">
                  + Schätzer hinzufügen
                </app-button>
              </div>
            } @else {
              @if (schaetzerStatusLaedt()) {
                <div class="status-message" role="status">Wird geladen…</div>
              } @else if (schaetzerStatusListe().length === 0) {
                <p class="empty-hint">Keine Schätzer-Daten verfügbar.</p>
              } @else {
                <div class="schaetzer-cards">
                  @for (s of schaetzerStatusListe(); track s.email) {
                    <app-card>
                      <div class="schaetzer-card">
                        <div class="schaetzer-card__avatar">{{ s.email.charAt(0).toUpperCase() }}</div>
                        <div class="schaetzer-card__info">
                          <span class="schaetzer-card__email">{{ s.email }}</span>
                          <app-progress-bar [value]="s.geschaetzteAnforderungen" [total]="s.gesamtAnforderungen" />
                          <span class="schaetzer-card__progress-text font-mono">{{ s.geschaetzteAnforderungen }} / {{ s.gesamtAnforderungen }}</span>
                        </div>
                        <app-badge [status]="schaetzerStatusLabel(s.status)" [small]="true" />
                      </div>
                    </app-card>
                  }
                </div>
              }
            }
          }

          <!-- Tab: Status & Fortschritt -->
          @if (aktiverTab() === 'status') {
            <div class="summary-cards">
              <app-card>
                <div class="summary-card summary-card--lime">
                  <span class="summary-card__value">{{ zusammenfassung().abgeschlossen }}</span>
                  <span class="summary-card__label">Abgeschlossen</span>
                </div>
              </app-card>
              <app-card>
                <div class="summary-card summary-card--amber">
                  <span class="summary-card__value">{{ zusammenfassung().inBearbeitung }}</span>
                  <span class="summary-card__label">In Bearbeitung</span>
                </div>
              </app-card>
              <app-card>
                <div class="summary-card summary-card--tertiary">
                  <span class="summary-card__value">{{ zusammenfassung().offen }}</span>
                  <span class="summary-card__label">Offen</span>
                </div>
              </app-card>
            </div>

            @if (schaetzerStatusLaedt()) {
              <div class="status-message" role="status">Wird geladen…</div>
            } @else if (schaetzerStatusListe().length > 0) {
              <div class="schaetzer-table" role="table" aria-label="Schätzer-Fortschrittsübersicht">
                <div class="table-header" role="row">
                  <span class="th" role="columnheader">E-Mail</span>
                  <span class="th" role="columnheader">Status</span>
                  <span class="th th--right" role="columnheader">Fortschritt</span>
                </div>
                @for (s of schaetzerStatusListe(); track s.email) {
                  <div class="table-row" role="row">
                    <span class="td" role="cell">{{ s.email }}</span>
                    <span class="td" role="cell">
                      <app-badge [status]="schaetzerStatusLabel(s.status)" [small]="true" />
                    </span>
                    <span class="td td--right" role="cell">
                      <app-progress-bar [value]="s.geschaetzteAnforderungen" [total]="s.gesamtAnforderungen" />
                      <span class="font-mono">{{ s.geschaetzteAnforderungen }} / {{ s.gesamtAnforderungen }}</span>
                    </span>
                  </div>
                }
              </div>
            }
          }
        </div>
      }
    </main>

    <!-- Dialogs -->
    @if (gruppeDialogSichtbar()) {
      <app-gruppe-dialog
        [modus]="gruppeDialogModus()"
        [initialBezeichnung]="gruppeDialogBezeichnung()"
        [initialBeschreibung]="gruppeDialogBeschreibung()"
        [reihenfolge]="gruppeDialogReihenfolge()"
        (speichern)="onGruppeSpeichern($event)"
        (schliessen)="gruppeDialogSchliessen()"
      />
    }

    @if (anforderungDialogSichtbar()) {
      <app-anforderung-dialog
        [modus]="anforderungDialogModus()"
        [initialBezeichnung]="anforderungDialogBezeichnung()"
        [initialBeschreibung]="anforderungDialogBeschreibung()"
        [reihenfolge]="anforderungDialogReihenfolge()"
        (speichern)="onAnforderungSpeichern($event)"
        (schliessen)="anforderungDialogSchliessen()"
      />
    }

    @if (schaetzerDialogSichtbar()) {
      <app-schaetzer-dialog
        (speichern)="onSchaetzerSpeichern($event)"
        (schliessen)="schaetzerDialogSchliessen()"
      />
    }

    @if (loeschenSichtbar()) {
      <app-confirm-dialog
        [message]="loeschenNachricht()"
        [danger]="loeschenGefaehrlich()"
        (confirm)="onLoeschenBestaetigt()"
        (cancel)="loeschenAbbrechen()"
      />
    }
  `,
  styles: `
    .detail-page {
      max-width: 960px;
      margin: 0 auto;
      padding: 2rem;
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

    /* Header */
    .detail-header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 1.5rem;
      gap: 1rem;
      flex-wrap: wrap;
    }

    .detail-header__title-row {
      display: flex;
      align-items: center;
      gap: 0.75rem;
    }

    .detail-header__name {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
    }

    .detail-header__date {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      margin-top: 0.25rem;
    }

    .detail-header__actions {
      display: flex;
      gap: 0.5rem;
      flex-shrink: 0;
    }

    /* Tab content */
    .tab-content {
      margin-top: 1.5rem;
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .tab-actions {
      display: flex;
      justify-content: flex-end;
      margin-bottom: 0.5rem;
    }

    .empty-hint {
      color: var(--color-text-tertiary);
      font-size: 0.875rem;
      padding: 0.75rem 0;
    }

    /* Gruppen */
    .gruppe-section__header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      cursor: pointer;
      gap: 1rem;
    }

    .gruppe-section__title-row {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .gruppe-section__toggle {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      flex-shrink: 0;
      width: 1rem;
    }

    .gruppe-section__name {
      color: var(--color-text-primary);
      font-size: 1rem;
      font-weight: 600;
    }

    .gruppe-section__count {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
    }

    .gruppe-section__beschreibung {
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      margin-top: 0.25rem;
      padding-left: 1.5rem;
    }

    .gruppe-section__actions {
      display: flex;
      align-items: center;
      gap: 0.25rem;
      flex-shrink: 0;
    }

    /* Anforderungen */
    .anforderung-list {
      border-top: 1px solid var(--color-border);
      margin-top: 0.75rem;
      padding-top: 0.5rem;
    }

    .anforderung-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0.5rem 0 0.5rem 1.5rem;
      border-bottom: 1px solid var(--color-border);
    }

    .anforderung-item:last-child {
      border-bottom: none;
    }

    .anforderung-item__info {
      flex: 1;
      min-width: 0;
    }

    .anforderung-item__name {
      color: var(--color-text-primary);
      font-size: 0.875rem;
      display: block;
    }

    .anforderung-item__beschreibung {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      display: block;
      margin-top: 0.125rem;
    }

    .anforderung-item__actions {
      display: flex;
      gap: 0.25rem;
      margin-left: 0.5rem;
      flex-shrink: 0;
    }

    /* Schätzer NEU */
    .schaetzer-neu {
      display: flex;
      flex-direction: column;
      gap: 1rem;
      margin-top: 1rem;
    }

    .email-list {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }

    .email-chip {
      background: rgba(28, 180, 198, 0.15);
      color: var(--color-teal);
      padding: 0.3rem 0.75rem;
      border-radius: 16px;
      font-size: 0.8125rem;
    }

    /* Schätzer Cards */
    .schaetzer-cards {
      display: flex;
      flex-direction: column;
      gap: 0.75rem;
    }

    .schaetzer-card {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .schaetzer-card__avatar {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 36px;
      height: 36px;
      border-radius: 50%;
      background: var(--color-purple);
      color: #fff;
      font-size: 0.875rem;
      font-weight: 600;
      flex-shrink: 0;
    }

    .schaetzer-card__info {
      flex: 1;
      min-width: 0;
      display: flex;
      flex-direction: column;
      gap: 0.25rem;
    }

    .schaetzer-card__email {
      color: var(--color-text-primary);
      font-size: 0.875rem;
      font-weight: 500;
    }

    .schaetzer-card__progress-text {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
    }

    /* Summary Cards */
    .summary-cards {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 1rem;
      margin-bottom: 1.5rem;
    }

    .summary-card {
      text-align: center;
      padding: 0.5rem 0;
    }

    .summary-card__value {
      display: block;
      font-size: 2rem;
      font-weight: 700;
      font-family: 'DM Mono', monospace;
    }

    .summary-card--lime .summary-card__value { color: var(--color-lime); }
    .summary-card--amber .summary-card__value { color: var(--color-amber); }
    .summary-card--tertiary .summary-card__value { color: var(--color-text-tertiary); }

    .summary-card__label {
      display: block;
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      margin-top: 0.25rem;
    }

    /* Schätzer Table */
    .schaetzer-table {
      background: var(--color-bg-secondary);
      border-radius: var(--radius-card, 10px);
      overflow: hidden;
      border: 1px solid var(--color-border);
    }

    .table-header {
      display: grid;
      grid-template-columns: 1fr 140px 180px;
      padding: 0.75rem 1.25rem;
      background: rgba(176, 190, 197, 0.08);
      border-bottom: 1px solid var(--color-border);
    }

    .th {
      color: var(--color-text-secondary);
      font-size: 0.75rem;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.03em;
    }

    .th--right { text-align: right; }

    .table-row {
      display: grid;
      grid-template-columns: 1fr 140px 180px;
      padding: 0.6rem 1.25rem;
      border-bottom: 1px solid var(--color-border);
      align-items: center;
    }

    .table-row:last-child { border-bottom: none; }

    .td {
      color: var(--color-text-primary);
      font-size: 0.875rem;
      display: flex;
      align-items: center;
    }

    .td--right {
      justify-content: flex-end;
      gap: 0.5rem;
    }
  `,
})
export class SchaetzanforderungDetailComponent implements OnInit {
  private readonly saService = inject(SchaetzanforderungService);
  private readonly projektService = inject(ProjektService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly saId = signal('');
  readonly detail = signal<SchaetzanforderungDetail | null>(null);
  readonly laedt = signal(false);
  readonly fehler = signal<string | null>(null);

  // Project info for breadcrumbs
  readonly projekt = signal<Projekt | null>(null);
  readonly projektId = signal('');

  // Tabs
  readonly aktiverTab = signal('anforderungen');

  // Collapsible groups
  readonly offeneGruppen = signal<Set<string>>(new Set());

  // Schätzer-Status
  readonly schaetzerStatusListe = signal<SchaetzerStatusInfo[]>([]);
  readonly schaetzerStatusLaedt = signal(false);

  // Konsolidierung
  readonly konsolidierungDaten = signal<KonsolidierungErgebnis | null>(null);
  readonly konsolidierungLaedt = signal(false);

  // Finale Werte (editable map: anforderungId -> number)
  readonly finaleWerte = signal<Record<string, number>>({});

  // Gruppe dialog
  readonly gruppeDialogSichtbar = signal(false);
  readonly gruppeDialogModus = signal<'erstellen' | 'bearbeiten'>('erstellen');
  readonly gruppeDialogBezeichnung = signal('');
  readonly gruppeDialogBeschreibung = signal('');
  readonly gruppeDialogReihenfolge = signal(0);
  private gruppeBearbeitenId = '';

  // Anforderung dialog
  readonly anforderungDialogSichtbar = signal(false);
  readonly anforderungDialogModus = signal<'erstellen' | 'bearbeiten'>('erstellen');
  readonly anforderungDialogBezeichnung = signal('');
  readonly anforderungDialogBeschreibung = signal('');
  readonly anforderungDialogReihenfolge = signal(0);
  private anforderungGruppeId = '';
  private anforderungBearbeitenId = '';

  // Schätzer dialog
  readonly schaetzerDialogSichtbar = signal(false);

  // Löschen / Bestätigung
  readonly loeschenSichtbar = signal(false);
  readonly loeschenNachricht = signal('');
  readonly loeschenGefaehrlich = signal(false);
  private loeschenAktion: (() => void) | null = null;

  // Computed
  readonly breadcrumbs = computed(() => {
    const p = this.projekt();
    const d = this.detail();
    return [
      { label: 'Projekte', route: ['/projekte'] },
      {
        label: p?.name ?? this.projektId() ?? '…',
        route: this.projektId() ? ['/projekte', this.projektId(), 'schaetzanforderungen'] : undefined,
      },
      { label: d?.bezeichnung ?? '…' },
    ];
  });

  readonly userName = computed(() => this.authService.aktuellerBenutzer()?.email);

  readonly verfuegbareTabs = computed(() => {
    const d = this.detail();
    const tabs = [
      { id: 'anforderungen', label: 'Anforderungen' },
      { id: 'schaetzer', label: 'Schätzer' },
    ];
    if (d && d.status !== 'NEU') {
      tabs.push({ id: 'status', label: 'Status & Fortschritt' });
    }
    return tabs;
  });

  readonly zusammenfassung = computed(() =>
    berechneSchaetzerZusammenfassung(this.schaetzerStatusListe()),
  );

  ngOnInit(): void {
    this.saId.set(this.route.snapshot.paramMap.get('id') ?? '');
    this.laden();
  }

  laden(): void {
    this.laedt.set(true);
    this.fehler.set(null);
    this.saService.detail(this.saId()).subscribe({
      next: (d) => {
        this.detail.set(d);
        this.laedt.set(false);
        // Open all groups by default
        this.offeneGruppen.set(new Set(d.gruppen.map(g => g.id)));
        this.ladeStatusAbhaengigeDaten(d);
        this.ladeProjektInfo();
      },
      error: () => {
        this.fehler.set('Schätzanforderung konnte nicht geladen werden.');
        this.laedt.set(false);
      },
    });
  }

  private ladeProjektInfo(): void {
    this.projektService.alleAbfragen().subscribe({
      next: (projekte) => {
        // Try to find the project that contains this SA
        // The SA detail doesn't include projektId, so we search all projects
        for (const p of projekte) {
          this.saService.auflisten(p.id).subscribe({
            next: (saList) => {
              if (saList.some(sa => sa.id === this.saId())) {
                this.projekt.set(p);
                this.projektId.set(p.id);
              }
            },
          });
        }
      },
    });
  }

  private ladeStatusAbhaengigeDaten(d: SchaetzanforderungDetail): void {
    if (d.status !== 'NEU') {
      this.schaetzerStatusLaedt.set(true);
      this.saService.schaetzerStatus(this.saId()).subscribe({
        next: (liste) => {
          this.schaetzerStatusListe.set(liste);
          this.schaetzerStatusLaedt.set(false);
        },
        error: () => { this.schaetzerStatusLaedt.set(false); },
      });
    }

    if (d.status === 'GESCHAETZT' || d.status === 'ABGESCHLOSSEN') {
      this.konsolidierungLaedt.set(true);
      this.saService.konsolidierung(this.saId()).subscribe({
        next: (ergebnis) => {
          this.konsolidierungDaten.set(ergebnis);
          this.konsolidierungLaedt.set(false);
          this.initialisiereFinaleWerte(d, ergebnis);
        },
        error: () => { this.konsolidierungLaedt.set(false); },
      });
    }
  }

  private initialisiereFinaleWerte(d: SchaetzanforderungDetail, konsolidierung: KonsolidierungErgebnis): void {
    const werte: Record<string, number> = {};
    for (const gruppe of d.gruppen) {
      for (const anf of gruppe.anforderungen) {
        if (anf.finalerWert != null) {
          werte[anf.id] = anf.finalerWert;
        } else {
          const k = konsolidierung.anforderungen[anf.id];
          if (k) {
            werte[anf.id] = k.mittelwert;
          }
        }
      }
    }
    this.finaleWerte.set(werte);
  }

  statusLabel(status: string): string {
    return getStatusLabel(status);
  }

  schaetzerStatusLabel(status: string): string {
    switch (status) {
      case 'OFFEN': return 'Offen';
      case 'IN_BEARBEITUNG': return 'In Bearbeitung';
      case 'ABGESCHLOSSEN': return 'Abgeschlossen';
      case 'ARCHIVIERT': return 'Archiviert';
      default: return status;
    }
  }

  kannStarten(): boolean {
    const d = this.detail();
    if (!d) return false;
    const hatSchaetzer = d.schaetzerEmails.length > 0;
    const hatAnforderungen = d.gruppen.some(g => g.anforderungen.length > 0);
    return hatSchaetzer && hatAnforderungen;
  }

  // ── Group collapse ─────────────────────────────────────────────────

  toggleGruppe(gruppeId: string): void {
    this.offeneGruppen.update(current => {
      const next = new Set(current);
      if (next.has(gruppeId)) {
        next.delete(gruppeId);
      } else {
        next.add(gruppeId);
      }
      return next;
    });
  }

  istGruppeOffen(gruppeId: string): boolean {
    return this.offeneGruppen().has(gruppeId);
  }

  // ── Konsolidierung Helpers ─────────────────────────────────────────

  getKonsolidierung(anforderungId: string): AnforderungKonsolidierung | null {
    return this.konsolidierungDaten()?.anforderungen[anforderungId] ?? null;
  }

  getFinaleWert(anforderungId: string): number | null {
    return this.finaleWerte()[anforderungId] ?? null;
  }

  setFinaleWert(anforderungId: string, wert: number): void {
    this.finaleWerte.update(current => ({ ...current, [anforderungId]: wert }));
  }

  gruppensumme(gruppe: GruppeDetail): number {
    const werte = this.finaleWerte();
    return gruppe.anforderungen.reduce((sum, anf) => sum + (werte[anf.id] ?? 0), 0);
  }

  gesamtsumme(): number {
    const d = this.detail();
    if (!d) return 0;
    return d.gruppen.reduce((sum, g) => sum + this.gruppensumme(g), 0);
  }

  // ── Navigation ─────────────────────────────────────────────────────

  abmelden(): void {
    this.authService.abmelden().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login']),
    });
  }

  schaetzerAnsichtOeffnen(): void {
    this.router.navigate(['/schaetzanforderungen', this.saId(), 'schaetzer-ansicht']);
  }

  konsolidierungOeffnen(): void {
    this.router.navigate(['/schaetzanforderungen', this.saId(), 'konsolidierung']);
  }

  // ── Schätzung starten ──────────────────────────────────────────────

  schaetzungStarten(): void {
    this.saService.starten(this.saId()).subscribe({
      next: () => this.laden(),
      error: () => this.fehler.set('Schätzung konnte nicht gestartet werden.'),
    });
  }

  // ── Manuell abschließen ────────────────────────────────────────────

  manuellAbschliessenAnfragen(): void {
    this.loeschenNachricht.set('Alle offenen Schätzdurchführungen werden automatisch abgeschlossen. Der Status wechselt auf "Geschätzt".');
    this.loeschenGefaehrlich.set(false);
    this.loeschenAktion = () => {
      this.saService.manuellAbschliessen(this.saId()).subscribe({
        next: () => { this.loeschenAbbrechen(); this.laden(); },
        error: () => { this.fehler.set('Manuelles Abschließen fehlgeschlagen.'); this.loeschenAbbrechen(); },
      });
    };
    this.loeschenSichtbar.set(true);
  }

  // ── Finalisieren ───────────────────────────────────────────────────

  finalisieren(): void {
    const werte = this.finaleWerte();
    this.saService.finalisieren(this.saId(), werte).subscribe({
      next: () => { this.fehler.set(null); this.laden(); },
      error: () => this.fehler.set('Finalisierung fehlgeschlagen.'),
    });
  }

  // ── Abschließen ────────────────────────────────────────────────────

  abschliessenAnfragen(): void {
    this.loeschenNachricht.set('Die Schätzanforderung wird endgültig abgeschlossen. Danach sind keine Änderungen mehr möglich.');
    this.loeschenGefaehrlich.set(false);
    this.loeschenAktion = () => {
      this.saService.abschliessen(this.saId()).subscribe({
        next: () => { this.loeschenAbbrechen(); this.laden(); },
        error: () => { this.fehler.set('Abschließen fehlgeschlagen.'); this.loeschenAbbrechen(); },
      });
    };
    this.loeschenSichtbar.set(true);
  }

  // ── Excel-Export ───────────────────────────────────────────────────

  exportieren(): void {
    this.saService.exportieren(this.saId()).subscribe({
      next: ({ blob, dateiname }) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = dateiname;
        a.click();
        URL.revokeObjectURL(url);
      },
      error: () => this.fehler.set('Excel-Export fehlgeschlagen.'),
    });
  }

  // ── Gruppe Dialog ──────────────────────────────────────────────────

  gruppeDialogOeffnen(modus: 'erstellen' | 'bearbeiten', gruppe?: GruppeDetail): void {
    this.gruppeDialogModus.set(modus);
    this.gruppeDialogBezeichnung.set(gruppe?.bezeichnung ?? '');
    this.gruppeDialogBeschreibung.set(gruppe?.beschreibung ?? '');
    this.gruppeDialogReihenfolge.set(gruppe?.reihenfolge ?? (this.detail()?.gruppen.length ?? 0));
    this.gruppeBearbeitenId = gruppe?.id ?? '';
    this.gruppeDialogSichtbar.set(true);
  }

  gruppeDialogSchliessen(): void { this.gruppeDialogSichtbar.set(false); }

  onGruppeSpeichern(data: GruppeFormData): void {
    if (this.gruppeDialogModus() === 'erstellen') {
      this.saService.gruppeErstellen(this.saId(), data).subscribe({
        next: () => { this.gruppeDialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Gruppe konnte nicht erstellt werden.'); this.gruppeDialogSchliessen(); },
      });
    } else {
      this.saService.gruppeBearbeiten(this.saId(), this.gruppeBearbeitenId, data).subscribe({
        next: () => { this.gruppeDialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Gruppe konnte nicht bearbeitet werden.'); this.gruppeDialogSchliessen(); },
      });
    }
  }

  gruppeLoeschenAnfragen(gruppe: GruppeDetail): void {
    this.loeschenNachricht.set(`Die Gruppe "${gruppe.bezeichnung}" und alle zugehörigen Anforderungen werden gelöscht.`);
    this.loeschenGefaehrlich.set(true);
    this.loeschenAktion = () => {
      this.saService.gruppeLoeschen(this.saId(), gruppe.id).subscribe({
        next: () => { this.loeschenAbbrechen(); this.laden(); },
        error: () => { this.fehler.set('Gruppe konnte nicht gelöscht werden.'); this.loeschenAbbrechen(); },
      });
    };
    this.loeschenSichtbar.set(true);
  }

  // ── Anforderung Dialog ─────────────────────────────────────────────

  anforderungDialogOeffnen(modus: 'erstellen' | 'bearbeiten', gruppeId: string, anf?: AnforderungDetail): void {
    this.anforderungDialogModus.set(modus);
    this.anforderungDialogBezeichnung.set(anf?.bezeichnung ?? '');
    this.anforderungDialogBeschreibung.set(anf?.beschreibung ?? '');
    this.anforderungGruppeId = gruppeId;
    this.anforderungBearbeitenId = anf?.id ?? '';
    const gruppe = this.detail()?.gruppen.find(g => g.id === gruppeId);
    this.anforderungDialogReihenfolge.set(anf?.reihenfolge ?? (gruppe?.anforderungen.length ?? 0));
    this.anforderungDialogSichtbar.set(true);
  }

  anforderungDialogSchliessen(): void { this.anforderungDialogSichtbar.set(false); }

  onAnforderungSpeichern(data: AnforderungFormData): void {
    if (this.anforderungDialogModus() === 'erstellen') {
      this.saService.anforderungErstellen(this.saId(), this.anforderungGruppeId, data).subscribe({
        next: () => { this.anforderungDialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Anforderung konnte nicht erstellt werden.'); this.anforderungDialogSchliessen(); },
      });
    } else {
      this.saService.anforderungBearbeiten(this.saId(), this.anforderungGruppeId, this.anforderungBearbeitenId, data).subscribe({
        next: () => { this.anforderungDialogSchliessen(); this.laden(); },
        error: () => { this.fehler.set('Anforderung konnte nicht bearbeitet werden.'); this.anforderungDialogSchliessen(); },
      });
    }
  }

  anforderungLoeschenAnfragen(anf: AnforderungDetail): void {
    this.loeschenNachricht.set(`Die Anforderung "${anf.bezeichnung}" wird unwiderruflich gelöscht.`);
    this.loeschenGefaehrlich.set(true);
    this.loeschenAktion = () => {
      this.saService.anforderungLoeschen(this.saId(), anf.id).subscribe({
        next: () => { this.loeschenAbbrechen(); this.laden(); },
        error: () => { this.fehler.set('Anforderung konnte nicht gelöscht werden.'); this.loeschenAbbrechen(); },
      });
    };
    this.loeschenSichtbar.set(true);
  }

  // ── Schätzer Dialog ────────────────────────────────────────────────

  schaetzerDialogOeffnen(): void { this.schaetzerDialogSichtbar.set(true); }
  schaetzerDialogSchliessen(): void { this.schaetzerDialogSichtbar.set(false); }

  onSchaetzerSpeichern(email: string): void {
    this.saService.schaetzerHinzufuegen(this.saId(), [email]).subscribe({
      next: () => { this.schaetzerDialogSchliessen(); this.laden(); },
      error: () => { this.fehler.set('Schätzer konnte nicht hinzugefügt werden.'); this.schaetzerDialogSchliessen(); },
    });
  }

  // ── Löschen Bestätigung ────────────────────────────────────────────

  loeschenAbbrechen(): void {
    this.loeschenSichtbar.set(false);
    this.loeschenAktion = null;
  }

  onLoeschenBestaetigt(): void {
    this.loeschenAktion?.();
  }
}
