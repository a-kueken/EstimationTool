import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DecimalPipe, DatePipe } from '@angular/common';
import { AuthService } from '../../core/services/auth.service';
import { ProjektService, Projekt } from '../../core/services/projekt.service';
import {
  SchaetzanforderungService,
  SchaetzanforderungDetail,
  KonsolidierungErgebnis,
  AnforderungKonsolidierung,
} from '../../core/services/schaetzanforderung.service';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { CardComponent } from '../../shared/components/card.component';
import { BadgeComponent } from '../../shared/components/badge.component';
import { NumericInputComponent } from '../../shared/components/numeric-input.component';
import { BannerComponent } from '../../shared/components/banner.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { berechneMinMaxMittel, berechneKonsolidierungsSummen } from './konsolidierung.utils';
import { getStatusLabel } from './schaetzanforderungen.utils';

@Component({
  selector: 'app-konsolidierung',
  standalone: true,
  imports: [
    DecimalPipe,
    DatePipe,
    TopbarComponent,
    CardComponent,
    BadgeComponent,
    NumericInputComponent,
    BannerComponent,
    ConfirmDialogComponent,
    ButtonComponent,
  ],
  template: `
    <app-topbar
      [breadcrumbs]="breadcrumbs()"
      [userName]="userName()"
      (logout)="abmelden()"
    />

    <main class="kons-page">
      @if (laedt()) {
        <div class="status-message" role="status" aria-live="polite">Wird geladen…</div>
      } @else if (fehler()) {
        <div class="status-message status-message--error" role="alert">{{ fehler() }}</div>
      } @else if (detail(); as d) {
        <!-- Success Banner -->
        @if (abgeschlossen()) {
          <app-banner type="success">
            Schätzanforderung abgeschlossen. Keine weiteren Änderungen möglich.
          </app-banner>
        }

        <!-- Header -->
        <div class="kons-header">
          <div class="kons-header__info">
            <h1 class="kons-header__title">Konsolidierung</h1>
            <h2 class="kons-header__sa-name">{{ d.bezeichnung }}</h2>
            <span class="kons-header__meta">{{ d.schaetzerEmails.length }} Schätzer</span>
          </div>
          <div class="kons-header__actions">
            <app-button variant="secondary" (click)="exportieren()">
              Excel-Export
            </app-button>
            @if (!abgeschlossen()) {
              <app-button variant="lime" (click)="abschliessenAnfragen()">
                Schätzanforderung abschließen
              </app-button>
            }
          </div>
        </div>

        <!-- Tables per group -->
        @for (gruppe of d.gruppen; track gruppe.id; let gi = $index) {
          <app-card>
            <h3 class="gruppe-title">{{ gruppe.bezeichnung }}</h3>
            @if (gruppe.beschreibung) {
              <p class="gruppe-beschreibung">{{ gruppe.beschreibung }}</p>
            }

            <div class="kons-table" role="table" [attr.aria-label]="'Konsolidierung ' + gruppe.bezeichnung">
              <!-- Table Header -->
              <div class="kons-table__header" role="row">
                <span class="kons-th kons-th--name" role="columnheader">Anforderung</span>
                @for (email of d.schaetzerEmails; track email) {
                  <span class="kons-th kons-th--schaetzer" role="columnheader">{{ email }}</span>
                }
                <span class="kons-th kons-th--stat" role="columnheader">Min</span>
                <span class="kons-th kons-th--stat" role="columnheader">Ø</span>
                <span class="kons-th kons-th--stat" role="columnheader">Max</span>
                <span class="kons-th kons-th--final" role="columnheader">Final (PT)</span>
              </div>

              <!-- Requirement Rows -->
              @for (anf of gruppe.anforderungen; track anf.id) {
                <div class="kons-table__row" role="row">
                  <div class="kons-td kons-td--name" role="cell">
                    <span class="anf-name">{{ anf.bezeichnung }}</span>
                    @if (anf.beschreibung) {
                      <span class="anf-beschreibung">{{ anf.beschreibung }}</span>
                    }
                  </div>
                  @for (email of d.schaetzerEmails; track email) {
                    <div class="kons-td kons-td--schaetzer" role="cell">
                      @if (getSchaetzerWert(anf.id, email); as sw) {
                        <span class="schaetzer-pt font-mono">{{ sw.wert | number:'1.1-1' }}</span>
                        @if (sw.kommentar) {
                          <span class="schaetzer-kommentar">{{ sw.kommentar }}</span>
                        }
                      } @else {
                        <span class="schaetzer-pt schaetzer-pt--leer font-mono">–</span>
                      }
                    </div>
                  }
                  <span class="kons-td kons-td--stat font-mono" role="cell">{{ getStats(anf.id).min | number:'1.1-1' }}</span>
                  <span class="kons-td kons-td--stat font-mono" role="cell">{{ getStats(anf.id).mittel | number:'1.1-1' }}</span>
                  <span class="kons-td kons-td--stat font-mono" role="cell">{{ getStats(anf.id).max | number:'1.1-1' }}</span>
                  <div class="kons-td kons-td--final" role="cell">
                    @if (abgeschlossen()) {
                      <span class="final-readonly font-mono">{{ finaleWerte()[anf.id] ?? 0 | number:'1.1-1' }}</span>
                    } @else {
                      <app-numeric-input
                        [value]="finaleWerte()[anf.id] ?? 0"
                        [min]="0"
                        [step]="0.5"
                        (valueChange)="setFinalerWert(anf.id, $event)"
                      />
                    }
                  </div>
                </div>
              }

              <!-- Group Subtotal Row -->
              <div class="kons-table__subtotal" role="row">
                <span class="kons-td kons-td--name kons-td--summe" role="cell">
                  Summe {{ gruppe.bezeichnung }}
                </span>
                @for (email of d.schaetzerEmails; track email) {
                  <span class="kons-td" role="cell"></span>
                }
                <span class="kons-td" role="cell"></span>
                <span class="kons-td" role="cell"></span>
                <span class="kons-td" role="cell"></span>
                <span class="kons-td kons-td--final kons-td--summe font-mono" role="cell">
                  {{ gruppenSumme(gi) | number:'1.1-1' }} PT
                </span>
              </div>
            </div>
          </app-card>
        }

        <!-- Total Row -->
        <div class="kons-total">
          <span class="kons-total__label">Gesamtsumme</span>
          <span class="kons-total__value font-mono">{{ gesamtSumme() | number:'1.1-1' }} PT</span>
        </div>
      }
    </main>

    <!-- Confirm Dialog -->
    @if (confirmSichtbar()) {
      <app-confirm-dialog
        [message]="'Nach dem Abschließen sind keine weiteren Änderungen möglich. Möchten Sie die Schätzanforderung jetzt abschließen?'"
        (confirm)="abschliessenBestaetigt()"
        (cancel)="confirmSchliessen()"
      />
    }
  `,
  styles: `
    .kons-page {
      max-width: 1200px;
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
    .kons-header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 1.5rem;
      gap: 1rem;
      flex-wrap: wrap;
    }

    .kons-header__title {
      color: var(--color-text-tertiary);
      font-size: 0.8125rem;
      font-weight: 500;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      margin-bottom: 0.25rem;
    }

    .kons-header__sa-name {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 0.25rem;
    }

    .kons-header__meta {
      color: var(--color-text-secondary);
      font-size: 0.875rem;
    }

    .kons-header__actions {
      display: flex;
      gap: 0.5rem;
      flex-shrink: 0;
    }

    /* Banner spacing */
    :host ::ng-deep app-banner {
      display: block;
      margin-bottom: 1.5rem;
    }

    /* Group Card */
    :host ::ng-deep app-card {
      display: block;
      margin-bottom: 1.5rem;
    }

    .gruppe-title {
      color: var(--color-text-primary);
      font-size: 1.0625rem;
      font-weight: 600;
      margin-bottom: 0.25rem;
    }

    .gruppe-beschreibung {
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      margin-bottom: 1rem;
      line-height: 1.4;
    }

    /* Table */
    .kons-table {
      overflow-x: auto;
      border: 1px solid var(--color-border);
      border-radius: var(--radius-input, 8px);
    }

    .kons-table__header {
      display: flex;
      padding: 0.625rem 1rem;
      background: rgba(176, 190, 197, 0.08);
      border-bottom: 1px solid var(--color-border);
      min-width: fit-content;
    }

    .kons-th {
      color: var(--color-text-secondary);
      font-size: 0.6875rem;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.03em;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .kons-th--name { flex: 2; min-width: 160px; }
    .kons-th--schaetzer { flex: 1; min-width: 100px; }
    .kons-th--stat { width: 64px; flex-shrink: 0; text-align: center; color: var(--color-teal); }
    .kons-th--final { width: 110px; flex-shrink: 0; text-align: center; }

    .kons-table__row,
    .kons-table__subtotal {
      display: flex;
      padding: 0.5rem 1rem;
      border-bottom: 1px solid var(--color-border);
      align-items: flex-start;
      min-width: fit-content;
    }

    .kons-table__row:last-child { border-bottom: none; }

    .kons-table__subtotal {
      background: rgba(176, 190, 197, 0.04);
      border-top: 1px solid var(--color-border);
    }

    .kons-td {
      font-size: 0.875rem;
      color: var(--color-text-primary);
      display: flex;
      flex-direction: column;
      gap: 0.125rem;
    }

    .kons-td--name { flex: 2; min-width: 160px; }
    .kons-td--schaetzer { flex: 1; min-width: 100px; }
    .kons-td--stat { width: 64px; flex-shrink: 0; text-align: center; color: var(--color-teal); justify-content: center; align-items: center; }
    .kons-td--final { width: 110px; flex-shrink: 0; text-align: center; justify-content: center; align-items: center; }
    .kons-td--summe { font-weight: 600; }

    .anf-name {
      color: var(--color-text-primary);
      font-size: 0.875rem;
    }

    .anf-beschreibung {
      color: var(--color-text-tertiary);
      font-size: 0.75rem;
      line-height: 1.3;
    }

    .schaetzer-pt {
      font-size: 0.875rem;
    }

    .schaetzer-pt--leer {
      color: var(--color-text-tertiary);
    }

    .schaetzer-kommentar {
      color: var(--color-purple);
      font-size: 0.75rem;
      font-style: italic;
      line-height: 1.3;
    }

    .final-readonly {
      color: var(--color-lime);
      font-weight: 600;
      font-size: 0.9375rem;
    }

    /* Total */
    .kons-total {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 1rem 1.25rem;
      background: var(--color-bg-secondary);
      border: 1px solid var(--color-border);
      border-radius: var(--radius-card, 10px);
    }

    .kons-total__label {
      color: var(--color-text-primary);
      font-size: 1rem;
      font-weight: 700;
    }

    .kons-total__value {
      color: var(--color-lime);
      font-size: 1.25rem;
      font-weight: 700;
    }
  `,
})
export class KonsolidierungComponent implements OnInit {
  private readonly saService = inject(SchaetzanforderungService);
  private readonly projektService = inject(ProjektService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly saId = signal('');
  readonly detail = signal<SchaetzanforderungDetail | null>(null);
  readonly konsolidierung = signal<KonsolidierungErgebnis | null>(null);
  readonly laedt = signal(false);
  readonly fehler = signal<string | null>(null);
  readonly abgeschlossen = signal(false);
  readonly confirmSichtbar = signal(false);

  // Project info for breadcrumbs
  readonly projekt = signal<Projekt | null>(null);
  readonly projektId = signal('');

  // Editable final values
  readonly finaleWerte = signal<Record<string, number>>({});

  readonly breadcrumbs = computed(() => {
    const p = this.projekt();
    const d = this.detail();
    return [
      { label: 'Projekte', route: ['/projekte'] },
      {
        label: p?.name ?? '…',
        route: this.projektId() ? ['/projekte', this.projektId(), 'schaetzanforderungen'] : undefined,
      },
      {
        label: d?.bezeichnung ?? '…',
        route: d ? ['/schaetzanforderungen', this.saId()] : undefined,
      },
      { label: 'Konsolidierung' },
    ];
  });

  readonly userName = computed(() => this.authService.aktuellerBenutzer()?.email);

  private readonly summenInput = computed(() => {
    const d = this.detail();
    if (!d) return { gruppen: [], finaleWerte: {} };
    const gruppen = d.gruppen.map(g => ({
      anforderungIds: g.anforderungen.map(a => a.id),
    }));
    return { gruppen, finaleWerte: this.finaleWerte() };
  });

  private readonly summen = computed(() => {
    const { gruppen, finaleWerte } = this.summenInput();
    return berechneKonsolidierungsSummen(gruppen, finaleWerte);
  });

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
        this.abgeschlossen.set(d.status === 'ABGESCHLOSSEN');
        this.ladeKonsolidierung(d);
        this.ladeProjektInfo();
      },
      error: () => {
        this.fehler.set('Konsolidierung konnte nicht geladen werden.');
        this.laedt.set(false);
      },
    });
  }

  private ladeKonsolidierung(d: SchaetzanforderungDetail): void {
    this.saService.konsolidierung(this.saId()).subscribe({
      next: (ergebnis) => {
        this.konsolidierung.set(ergebnis);
        this.initialisiereFinaleWerte(d, ergebnis);
        this.laedt.set(false);
      },
      error: () => {
        this.fehler.set('Konsolidierungsdaten konnten nicht geladen werden.');
        this.laedt.set(false);
      },
    });
  }

  private ladeProjektInfo(): void {
    this.projektService.alleAbfragen().subscribe({
      next: (projekte) => {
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

  private initialisiereFinaleWerte(d: SchaetzanforderungDetail, kons: KonsolidierungErgebnis): void {
    const werte: Record<string, number> = {};
    for (const gruppe of d.gruppen) {
      for (const anf of gruppe.anforderungen) {
        if (anf.finalerWert != null) {
          werte[anf.id] = anf.finalerWert;
        } else {
          const k = kons.anforderungen[anf.id];
          werte[anf.id] = k?.mittelwert ?? 0;
        }
      }
    }
    this.finaleWerte.set(werte);
  }

  getSchaetzerWert(anforderungId: string, email: string): { wert: number; kommentar: string | null } | null {
    const kons = this.konsolidierung();
    if (!kons) return null;
    const anfKons = kons.anforderungen[anforderungId];
    if (!anfKons) return null;
    return anfKons.schaetzerWerte.find(sw => sw.email === email) ?? null;
  }

  getStats(anforderungId: string): { min: number; mittel: number; max: number } {
    const kons = this.konsolidierung();
    if (!kons) return { min: 0, mittel: 0, max: 0 };
    const anfKons = kons.anforderungen[anforderungId];
    if (!anfKons) return { min: 0, mittel: 0, max: 0 };
    const werte = anfKons.schaetzerWerte.map(sw => sw.wert);
    return berechneMinMaxMittel(werte);
  }

  setFinalerWert(anforderungId: string, wert: number): void {
    this.finaleWerte.update(current => ({ ...current, [anforderungId]: wert }));
    // Auto-save final value
    this.saService.finalisieren(this.saId(), { [anforderungId]: wert }).subscribe();
  }

  gruppenSumme(gruppenIndex: number): number {
    return this.summen().gruppenSummen[String(gruppenIndex)] ?? 0;
  }

  gesamtSumme(): number {
    return this.summen().gesamt;
  }

  abschliessenAnfragen(): void {
    this.confirmSichtbar.set(true);
  }

  confirmSchliessen(): void {
    this.confirmSichtbar.set(false);
  }

  abschliessenBestaetigt(): void {
    this.confirmSichtbar.set(false);
    this.saService.abschliessen(this.saId()).subscribe({
      next: () => {
        this.abgeschlossen.set(true);
        this.laden();
      },
      error: () => {
        this.fehler.set('Schätzanforderung konnte nicht abgeschlossen werden.');
      },
    });
  }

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
      error: () => {
        this.fehler.set('Export konnte nicht erstellt werden.');
      },
    });
  }

  abmelden(): void {
    this.authService.abmelden().subscribe({
      next: () => this.router.navigate(['/login']),
      error: () => this.router.navigate(['/login']),
    });
  }
}
