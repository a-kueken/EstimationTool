import { Component, inject, signal, computed, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { Subject, debounceTime, switchMap, takeUntil } from 'rxjs';
import {
  SchaetzdurchfuehrungService,
  SchaetzdurchfuehrungDetailsResponse,
  GruppeDto,
} from '../../core/services/schaetzdurchfuehrung.service';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { CardComponent } from '../../shared/components/card.component';
import { NumericInputComponent } from '../../shared/components/numeric-input.component';
import { TextareaComponent } from '../../shared/components/textarea.component';
import { ProgressBarComponent } from '../../shared/components/progress-bar.component';
import { BannerComponent } from '../../shared/components/banner.component';
import { ModalComponent } from '../../shared/components/modal.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { berechnePTSummen } from './schaetzer-ansicht.utils';

@Component({
  selector: 'app-schaetzer-ansicht',
  standalone: true,
  imports: [
    DecimalPipe,
    TopbarComponent,
    CardComponent,
    NumericInputComponent,
    TextareaComponent,
    ProgressBarComponent,
    BannerComponent,
    ModalComponent,
    ButtonComponent,
    ConfirmDialogComponent,
  ],
  template: `
    @if (erfolgreich()) {
      <!-- Success Screen -->
      <div class="success-screen">
        <div class="success-card">
          <div class="success-icon" aria-hidden="true">✓</div>
          <h1 class="success-title">Schätzdurchführung abgeschlossen</h1>
          <p class="success-text">
            Ihre Schätzung wurde erfolgreich übermittelt. Vielen Dank!
          </p>
          <app-button variant="teal" (click)="zurueckZurUebersicht()">
            Schätzung ansehen
          </app-button>
        </div>
      </div>
    } @else {
      <!-- Topbar: minimal with logo, email, back -->
      <app-topbar
        [minimal]="true"
        [userName]="details()?.schaetzerEmail"
      />

      <div class="page">
        @if (laedt()) {
          <div class="status-message" role="status">Schätzdurchführung wird geladen…</div>
        } @else if (fehler()) {
          <div class="error-card" role="alert">
            <span class="error-icon">⚠️</span>
            <h2 class="error-title">Fehler</h2>
            <p class="error-text">{{ fehler() }}</p>
            <app-button variant="secondary" (click)="zurueck()">Zurück</app-button>
          </div>
        } @else if (details(); as d) {
          <!-- Header Section -->
          <section class="header-section">
            <div class="header-top">
              <button class="back-btn" (click)="zurueck()" type="button" aria-label="Zurück">
                ← Zurück
              </button>
            </div>
            <h1 class="header-label">Schätzdurchführung</h1>
            <h2 class="header-sa-name">{{ d.schaetzanforderungBezeichnung }}</h2>
            <div class="header-progress">
              <app-progress-bar [value]="geschaetzteAnzahl()" [total]="gesamtAnzahl()" />
              <span class="header-progress-text">
                {{ geschaetzteAnzahl() }} von {{ gesamtAnzahl() }} geschätzt
              </span>
            </div>
          </section>

          <!-- Info Banner -->
          <app-banner type="info">
            Bitte schätzen Sie den Aufwand für jede Anforderung in Personentagen (PT).
            Verwenden Sie 0,5 PT als kleinste Einheit.
          </app-banner>

          <!-- Groups with Requirements -->
          @for (gruppe of d.gruppen; track gruppe.id) {
            <app-card>
              <div class="gruppe-header">
                <div class="gruppe-info">
                  <h3 class="gruppe-name">{{ gruppe.bezeichnung }}</h3>
                  @if (gruppe.beschreibung) {
                    <p class="gruppe-beschreibung">{{ gruppe.beschreibung }}</p>
                  }
                </div>
                <span class="gruppe-summe font-mono">
                  {{ ptSummen().gruppenSummen[gruppe.id] ?? 0 | number:'1.1-1' }} PT
                </span>
              </div>

              @for (anf of gruppe.anforderungen; track anf.id) {
                <div class="anforderung-row">
                  <div class="anf-info">
                    <span class="anf-name">{{ anf.bezeichnung }}</span>
                    @if (anf.beschreibung) {
                      <span class="anf-beschreibung">{{ anf.beschreibung }}</span>
                    }
                  </div>
                  <div class="anf-inputs">
                    <div class="anf-input-group">
                      <label class="anf-label" [attr.for]="'pt-' + anf.id">PERSONENTAGE</label>
                      <app-numeric-input
                        [value]="getWert(anf.id)"
                        [placeholder]="'0'"
                        [min]="0"
                        [step]="0.5"
                        (valueChange)="setWert(anf.id, $event)"
                      />
                    </div>
                    <div class="anf-input-group anf-input-group--comment">
                      <label class="anf-label" [attr.for]="'kommentar-' + anf.id">KOMMENTAR</label>
                      <app-textarea
                        [value]="getKommentar(anf.id)"
                        [placeholder]="'Optionaler Kommentar…'"
                        [rows]="2"
                        (valueChange)="setKommentar(anf.id, $event)"
                      />
                    </div>
                  </div>
                </div>
              }
            </app-card>
          }

          <!-- Spacer for sticky bar -->
          <div class="bottom-spacer"></div>
        }
      </div>

      <!-- Sticky Bottom Bar -->
      @if (details() && !laedt() && !fehler()) {
        <div class="sticky-bar">
          <div class="sticky-bar__content">
            <div class="sticky-bar__total">
              <span class="sticky-bar__label">Gesamtaufwand:</span>
              <span class="sticky-bar__value font-mono">
                {{ ptSummen().gesamt | number:'1.1-1' }} PT
              </span>
            </div>
            <div class="sticky-bar__actions">
              @if (speicherStatus()) {
                <span class="save-indicator">{{ speicherStatus() }}</span>
              }
              <app-button variant="ghost" (click)="zwischenspeichern()">
                Zwischenspeichern
              </app-button>
              <app-button variant="lime" (click)="abschliessenAnfragen()">
                Schätzung abschließen ✓
              </app-button>
            </div>
          </div>
        </div>
      }
    }

    <!-- Modal: incomplete estimation warning -->
    @if (warnungSichtbar()) {
      <app-modal title="Unvollständige Schätzung" (close)="warnungSchliessen()">
        <p class="warn-message">
          Sie haben erst {{ geschaetzteAnzahl() }} von {{ gesamtAnzahl() }} Anforderungen geschätzt.
          Möchten Sie die Schätzung trotzdem abschließen?
        </p>
        <div class="warn-actions">
          <app-button variant="secondary" (click)="warnungSchliessen()">
            Zurück zur Schätzung
          </app-button>
          <app-button variant="lime" (click)="abschliessen()">
            Trotzdem abschließen
          </app-button>
        </div>
      </app-modal>
    }
  `,
  styles: `
    /* Success Screen */
    .success-screen {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--color-bg-primary);
      padding: 2rem;
    }

    .success-card {
      text-align: center;
      max-width: 420px;
    }

    .success-icon {
      width: 64px;
      height: 64px;
      border-radius: 50%;
      background: var(--color-lime);
      color: #000;
      font-size: 2rem;
      font-weight: 700;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 1.5rem;
    }

    .success-title {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 0.75rem;
    }

    .success-text {
      color: var(--color-text-secondary);
      font-size: 0.9375rem;
      line-height: 1.5;
      margin-bottom: 2rem;
    }

    /* Page */
    .page {
      max-width: 960px;
      margin: 0 auto;
      padding: 2rem 1.5rem;
    }

    .status-message {
      color: var(--color-text-secondary);
      text-align: center;
      padding: 3rem 1rem;
    }

    .error-card {
      background: var(--color-bg-secondary);
      border-radius: var(--radius-modal, 12px);
      padding: 2.5rem;
      text-align: center;
      margin-top: 2rem;
      border: 1px solid rgba(255, 35, 47, 0.2);
    }

    .error-icon { font-size: 2.5rem; display: block; margin-bottom: 1rem; }
    .error-title { color: var(--color-red); font-size: 1.15rem; font-weight: 700; margin-bottom: 0.5rem; }
    .error-text { color: var(--color-text-secondary); font-size: 0.9rem; margin-bottom: 1.5rem; }

    /* Header Section */
    .header-section {
      margin-bottom: 1.5rem;
    }

    .header-top {
      margin-bottom: 1rem;
    }

    .back-btn {
      background: none;
      border: none;
      color: var(--color-text-secondary);
      font-family: inherit;
      font-size: 0.875rem;
      cursor: pointer;
      padding: 4px 0;
    }

    .back-btn:hover {
      color: var(--color-text-primary);
    }

    .header-label {
      color: var(--color-text-tertiary);
      font-size: 0.8125rem;
      font-weight: 500;
      text-transform: uppercase;
      letter-spacing: 0.05em;
      margin-bottom: 0.25rem;
    }

    .header-sa-name {
      color: var(--color-text-primary);
      font-size: 1.5rem;
      font-weight: 700;
      margin-bottom: 1rem;
    }

    .header-progress {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .header-progress app-progress-bar {
      flex: 1;
    }

    .header-progress-text {
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      white-space: nowrap;
    }

    /* Banner spacing */
    :host ::ng-deep app-banner {
      display: block;
      margin-bottom: 1.5rem;
    }

    /* Group Card */
    :host ::ng-deep app-card {
      display: block;
      margin-bottom: 1rem;
    }

    .gruppe-header {
      display: flex;
      align-items: flex-start;
      justify-content: space-between;
      margin-bottom: 1rem;
      gap: 1rem;
    }

    .gruppe-info { flex: 1; min-width: 0; }

    .gruppe-name {
      color: var(--color-text-primary);
      font-size: 1.0625rem;
      font-weight: 600;
    }

    .gruppe-beschreibung {
      color: var(--color-text-secondary);
      font-size: 0.8125rem;
      margin-top: 0.25rem;
      line-height: 1.4;
    }

    .gruppe-summe {
      color: var(--color-teal);
      font-size: 0.9375rem;
      font-weight: 700;
      flex-shrink: 0;
    }

    /* Anforderung Row */
    .anforderung-row {
      padding: 1rem 0;
      border-top: 1px solid var(--color-border);
    }

    .anf-info { margin-bottom: 0.75rem; }

    .anf-name {
      color: var(--color-text-primary);
      font-size: 0.9375rem;
      display: block;
    }

    .anf-beschreibung {
      color: var(--color-text-tertiary);
      font-size: 0.8125rem;
      display: block;
      margin-top: 0.25rem;
      line-height: 1.4;
    }

    .anf-inputs {
      display: flex;
      gap: 1rem;
      flex-wrap: wrap;
    }

    .anf-input-group {
      display: flex;
      flex-direction: column;
      gap: 0.375rem;
    }

    .anf-input-group--comment {
      flex: 1;
      min-width: 200px;
    }

    .anf-label {
      color: var(--color-text-tertiary);
      font-size: 0.6875rem;
      font-weight: 600;
      text-transform: uppercase;
      letter-spacing: 0.05em;
    }

    /* Bottom spacer for sticky bar */
    .bottom-spacer {
      height: 80px;
    }

    /* Sticky Bottom Bar */
    .sticky-bar {
      position: fixed;
      bottom: 0;
      left: 0;
      right: 0;
      background: var(--color-bg-secondary);
      border-top: 1px solid var(--color-border);
      padding: 0.875rem 1.5rem;
      z-index: 100;
    }

    .sticky-bar__content {
      max-width: 960px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 1rem;
    }

    .sticky-bar__total {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .sticky-bar__label {
      color: var(--color-text-secondary);
      font-size: 0.9375rem;
      font-weight: 500;
    }

    .sticky-bar__value {
      color: var(--color-lime);
      font-size: 1.125rem;
      font-weight: 700;
    }

    .sticky-bar__actions {
      display: flex;
      align-items: center;
      gap: 0.75rem;
    }

    .save-indicator {
      color: var(--color-text-tertiary);
      font-size: 0.8125rem;
      font-style: italic;
    }

    /* Modal warning */
    .warn-message {
      color: var(--color-text-secondary);
      font-size: 0.9rem;
      line-height: 1.5;
      margin-bottom: 1.5rem;
    }

    .warn-actions {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
    }
  `,
})
export class SchaetzerAnsichtComponent implements OnInit, OnDestroy {
  private readonly dfService = inject(SchaetzdurchfuehrungService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroy$ = new Subject<void>();
  private readonly saveSubject$ = new Subject<{
    anforderungId: string;
    wert: number;
    kommentar: string | null;
  }>();

  readonly details = signal<SchaetzdurchfuehrungDetailsResponse | null>(null);
  readonly laedt = signal(true);
  readonly fehler = signal<string | null>(null);
  readonly speicherStatus = signal<string | null>(null);
  readonly erfolgreich = signal(false);
  readonly warnungSichtbar = signal(false);

  // Local editable state
  readonly werte = signal<Record<string, number | null>>({});
  readonly kommentare = signal<Record<string, string | null>>({});

  readonly ptSummen = computed(() => {
    const d = this.details();
    if (!d) return { gruppenSummen: {}, gesamt: 0 };
    return berechnePTSummen(d.gruppen, this.werte());
  });

  readonly gesamtAnzahl = computed(() => {
    const d = this.details();
    if (!d) return 0;
    return d.gruppen.reduce((sum, g) => sum + g.anforderungen.length, 0);
  });

  readonly geschaetzteAnzahl = computed(() => {
    const d = this.details();
    if (!d) return 0;
    const w = this.werte();
    return d.gruppen
      .flatMap(g => g.anforderungen)
      .filter(a => w[a.id] != null && w[a.id]! > 0)
      .length;
  });

  ngOnInit(): void {
    const token = this.route.snapshot.paramMap.get('id') ?? '';
    this.laden(token);
    this.setupAutoSave();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private laden(token: string): void {
    this.laedt.set(true);
    this.fehler.set(null);
    this.dfService.fuerInviteToken(token).subscribe({
      next: (d) => {
        this.details.set(d);
        this.initialisiereWerte(d);
        this.laedt.set(false);
      },
      error: (err) => {
        this.laedt.set(false);
        if (err.status === 410) {
          this.fehler.set('Dieser Link ist abgelaufen. Bitte wenden Sie sich an den Projektmanager.');
        } else if (err.status === 400) {
          this.fehler.set('Dieser Link ist ungültig. Bitte überprüfen Sie die URL.');
        } else {
          this.fehler.set('Die Schätzdurchführung konnte nicht geladen werden. Bitte versuchen Sie es später erneut.');
        }
      },
    });
  }

  private initialisiereWerte(d: SchaetzdurchfuehrungDetailsResponse): void {
    const w: Record<string, number | null> = {};
    const k: Record<string, string | null> = {};
    for (const gruppe of d.gruppen) {
      for (const anf of gruppe.anforderungen) {
        const pos = d.schaetzpositionen[anf.id];
        w[anf.id] = pos?.wert ?? null;
        k[anf.id] = pos?.kommentar ?? null;
      }
    }
    this.werte.set(w);
    this.kommentare.set(k);
  }

  private setupAutoSave(): void {
    this.saveSubject$
      .pipe(
        debounceTime(800),
        switchMap(({ anforderungId, wert, kommentar }) => {
          this.speicherStatus.set('Speichert…');
          const id = this.details()!.id;
          return this.dfService.schaetzwertEintragen(id, anforderungId, wert, kommentar);
        }),
        takeUntil(this.destroy$),
      )
      .subscribe({
        next: () => {
          this.speicherStatus.set('Gespeichert ✓');
          setTimeout(() => this.speicherStatus.set(null), 2000);
        },
        error: () => {
          this.speicherStatus.set('Fehler beim Speichern');
          setTimeout(() => this.speicherStatus.set(null), 3000);
        },
      });
  }

  getWert(anforderungId: string): number {
    return this.werte()[anforderungId] ?? 0;
  }

  setWert(anforderungId: string, wert: number): void {
    this.werte.update(current => ({ ...current, [anforderungId]: wert }));
    this.saveSubject$.next({
      anforderungId,
      wert,
      kommentar: this.kommentare()[anforderungId] ?? null,
    });
  }

  getKommentar(anforderungId: string): string {
    return this.kommentare()[anforderungId] ?? '';
  }

  setKommentar(anforderungId: string, kommentar: string): void {
    this.kommentare.update(current => ({ ...current, [anforderungId]: kommentar }));
    const wert = this.werte()[anforderungId];
    if (wert != null && wert >= 0) {
      this.saveSubject$.next({ anforderungId, wert, kommentar });
    }
  }

  zwischenspeichern(): void {
    // Trigger save for all values that have been entered
    const d = this.details();
    if (!d) return;
    const w = this.werte();
    const k = this.kommentare();
    for (const gruppe of d.gruppen) {
      for (const anf of gruppe.anforderungen) {
        const wert = w[anf.id];
        if (wert != null && wert >= 0) {
          this.saveSubject$.next({
            anforderungId: anf.id,
            wert,
            kommentar: k[anf.id] ?? null,
          });
        }
      }
    }
  }

  abschliessenAnfragen(): void {
    if (this.geschaetzteAnzahl() < this.gesamtAnzahl()) {
      this.warnungSichtbar.set(true);
    } else {
      this.abschliessen();
    }
  }

  warnungSchliessen(): void {
    this.warnungSichtbar.set(false);
  }

  abschliessen(): void {
    this.warnungSichtbar.set(false);
    const d = this.details();
    if (!d) return;
    this.dfService.abschliessen(d.id).subscribe({
      next: () => {
        this.erfolgreich.set(true);
      },
      error: () => {
        this.fehler.set('Schätzung konnte nicht abgeschlossen werden.');
      },
    });
  }

  zurueck(): void {
    window.history.back();
  }

  zurueckZurUebersicht(): void {
    // Navigate back to the same view to show the read-only estimation
    window.location.reload();
  }
}
