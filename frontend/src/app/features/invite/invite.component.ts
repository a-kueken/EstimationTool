import { Component, inject, signal, OnInit, OnDestroy, computed } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, debounceTime, switchMap, takeUntil } from 'rxjs';
import {
  SchaetzdurchfuehrungService,
  SchaetzdurchfuehrungDetailsResponse,
  GruppeDto,
} from '../../core/services/schaetzdurchfuehrung.service';
import { TopbarComponent } from '../../shared/components/topbar.component';
import { CardComponent } from '../../shared/components/card.component';
import { FieldComponent } from '../../shared/components/field.component';
import { NumericInputComponent } from '../../shared/components/numeric-input.component';
import { TextareaComponent } from '../../shared/components/textarea.component';
import { BadgeComponent } from '../../shared/components/badge.component';
import { ProgressBarComponent } from '../../shared/components/progress-bar.component';
import { BannerComponent } from '../../shared/components/banner.component';
import { ButtonComponent } from '../../shared/components/button.component';
import { ModalComponent } from '../../shared/components/modal.component';
import { berechnePTSummen } from '../schaetzanforderungen/schaetzer-ansicht.utils';
import { statusLabel, statusBadgeLabel } from './invite.utils';

@Component({
  selector: 'app-invite',
  standalone: true,
  imports: [
    DecimalPipe,
    FormsModule,
    TopbarComponent,
    CardComponent,
    FieldComponent,
    NumericInputComponent,
    TextareaComponent,
    BadgeComponent,
    ProgressBarComponent,
    BannerComponent,
    ButtonComponent,
    ModalComponent,
  ],
  template: `
    <!-- Topbar: minimal with logo + estimator email, no breadcrumbs -->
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
          <h2 class="error-title">{{ fehlerTitel() }}</h2>
          <p class="error-text">{{ fehler() }}</p>
        </div>
      } @else if (details(); as d) {
        <!-- Header Section -->
        <section class="header-section">
          <div class="header-top">
            <h1 class="header-label">Schätzdurchführung</h1>
            <app-badge [status]="statusBadgeLabel(d.status)" />
          </div>
          <h2 class="header-sa-name">{{ d.schaetzanforderungBezeichnung }}</h2>
          <div class="header-progress">
            <app-progress-bar [value]="geschaetzteAnzahl()" [total]="gesamtAnzahl()" />
            <span class="header-progress-text">
              {{ geschaetzteAnzahl() }} von {{ gesamtAnzahl() }} geschätzt
            </span>
          </div>
        </section>

        @if (istArchiviert()) {
          <app-banner type="warn">
            🔒 Diese Schätzung ist archiviert und kann nicht mehr bearbeitet werden.
          </app-banner>
        } @else if (istBearbeitbar()) {
          <app-banner type="info">
            Bitte schätzen Sie den Aufwand für jede Anforderung in Personentagen (PT).
            Verwenden Sie 0,5 PT als kleinste Einheit.
          </app-banner>
        } @else if (d.status === 'ABGESCHLOSSEN') {
          <app-banner type="success">
            Ihre Schätzung wurde abgeschlossen. Vielen Dank!
          </app-banner>
        }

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
                    <label class="anf-label">PERSONENTAGE</label>
                    @if (istBearbeitbar()) {
                      <app-numeric-input
                        [value]="getWert(anf.id)"
                        [placeholder]="'0'"
                        [min]="0"
                        [step]="0.5"
                        (valueChange)="setWert(anf.id, $event)"
                      />
                    } @else {
                      <span class="pt-readonly font-mono">{{ getWert(anf.id) | number:'1.1-1' }}</span>
                    }
                  </div>
                  <div class="anf-input-group anf-input-group--comment">
                    <label class="anf-label">KOMMENTAR</label>
                    @if (istBearbeitbar()) {
                      <app-textarea
                        [value]="getKommentar(anf.id)"
                        [placeholder]="'Optionaler Kommentar…'"
                        [rows]="2"
                        (valueChange)="setKommentar(anf.id, $event)"
                      />
                    } @else {
                      <span class="kommentar-readonly">{{ getKommentar(anf.id) || '–' }}</span>
                    }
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
            @if (istBearbeitbar()) {
              <app-button variant="lime" (click)="abschliessenAnfragen()">
                Schätzung abschließen ✓
              </app-button>
            }
            @if (details()!.status === 'ABGESCHLOSSEN') {
              <app-button variant="amber" (click)="wiedereroeffnen()">
                🔄 Wiedereröffnen
              </app-button>
            }
          </div>
        </div>
      </div>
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

    <!-- Modal: confirm close -->
    @if (dialogSichtbar()) {
      <app-modal [title]="dialogTitel()" (close)="dialogSchliessen()">
        <p class="warn-message">{{ dialogNachricht() }}</p>
        <div class="warn-actions">
          <app-button variant="secondary" (click)="dialogSchliessen()">
            Abbrechen
          </app-button>
          <app-button variant="lime" (click)="onDialogBestaetigt()">
            {{ dialogBestaetigungsText() }}
          </app-button>
        </div>
      </app-modal>
    }
  `,
  styles: `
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
    .error-text { color: var(--color-text-secondary); font-size: 0.9rem; }

    /* Header Section */
    .header-section {
      margin-bottom: 1.5rem;
    }

    .header-top {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      margin-bottom: 0.25rem;
    }

    .header-label {
      color: var(--color-text-tertiary);
      font-size: 0.8125rem;
      font-weight: 500;
      text-transform: uppercase;
      letter-spacing: 0.05em;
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

    .pt-readonly {
      color: var(--color-teal);
      font-size: 0.9375rem;
      font-weight: 600;
      padding: 10px 14px;
    }

    .kommentar-readonly {
      color: var(--color-text-secondary);
      font-size: 0.875rem;
      font-style: italic;
      padding: 10px 14px;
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
export class InviteComponent implements OnInit, OnDestroy {
  private readonly dfService = inject(SchaetzdurchfuehrungService);
  private readonly route = inject(ActivatedRoute);
  private readonly destroy$ = new Subject<void>();
  private readonly saveSubject$ = new Subject<{ anforderungId: string; wert: number; kommentar: string | null }>();

  readonly details = signal<SchaetzdurchfuehrungDetailsResponse | null>(null);
  readonly laedt = signal(true);
  readonly fehler = signal<string | null>(null);
  readonly fehlerTitel = signal('Fehler');
  readonly speicherStatus = signal<string | null>(null);

  // Local editable state: anforderungId → { wert, kommentar }
  readonly werte = signal<Record<string, number | null>>({});
  readonly kommentare = signal<Record<string, string | null>>({});

  // Dialog state (for abschliessen confirmation)
  readonly dialogSichtbar = signal(false);
  readonly dialogTitel = signal('');
  readonly dialogNachricht = signal('');
  readonly dialogBestaetigungsText = signal('');
  private dialogAktion: (() => void) | null = null;

  // Warning modal for incomplete estimation
  readonly warnungSichtbar = signal(false);

  readonly istBearbeitbar = computed(() => {
    const d = this.details();
    if (!d) return false;
    return d.status === 'OFFEN' || d.status === 'IN_BEARBEITUNG';
  });

  readonly istArchiviert = computed(() => {
    const d = this.details();
    return d?.status === 'ARCHIVIERT';
  });

  readonly ptSummen = computed(() => {
    const d = this.details();
    if (!d) return { gruppenSummen: {} as Record<string, number>, gesamt: 0 };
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

  // Expose pure function to template
  readonly statusBadgeLabel = statusBadgeLabel;

  ngOnInit(): void {
    const token = this.route.snapshot.paramMap.get('token') ?? '';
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
          this.fehlerTitel.set('Link abgelaufen');
          this.fehler.set('Dieser Invite-Link ist abgelaufen. Bitte wenden Sie sich an den Projektmanager für einen neuen Link.');
        } else if (err.status === 400) {
          this.fehlerTitel.set('Ungültiger Link');
          this.fehler.set('Dieser Invite-Link ist ungültig. Bitte überprüfen Sie die URL.');
        } else {
          this.fehlerTitel.set('Fehler');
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
    this.saveSubject$.pipe(
      debounceTime(800),
      switchMap(({ anforderungId, wert, kommentar }) => {
        this.speicherStatus.set('Speichert…');
        const id = this.details()!.id;
        return this.dfService.schaetzwertEintragen(id, anforderungId, wert, kommentar);
      }),
      takeUntil(this.destroy$),
    ).subscribe({
      next: () => {
        this.speicherStatus.set('Gespeichert ✓');
        // Update status locally if it was OFFEN
        const d = this.details();
        if (d && d.status === 'OFFEN') {
          this.details.set({ ...d, status: 'IN_BEARBEITUNG' });
        }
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
    if (wert >= 0) {
      this.saveSubject$.next({
        anforderungId,
        wert,
        kommentar: this.kommentare()[anforderungId] ?? null,
      });
    }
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

  gruppensumme(gruppe: GruppeDto): number {
    const w = this.werte();
    return gruppe.anforderungen.reduce((sum, anf) => sum + (w[anf.id] ?? 0), 0);
  }

  gesamtsumme(): number {
    const d = this.details();
    if (!d) return 0;
    return d.gruppen.reduce((sum, g) => sum + this.gruppensumme(g), 0);
  }

  abschliessenAnfragen(): void {
    const d = this.details();
    if (!d) return;

    if (this.geschaetzteAnzahl() < this.gesamtAnzahl()) {
      this.warnungSichtbar.set(true);
    } else {
      this.dialogTitel.set('Schätzung abschließen');
      this.dialogNachricht.set('Möchten Sie Ihre Schätzung abschließen?');
      this.dialogBestaetigungsText.set('Abschließen');
      this.dialogAktion = () => this.abschliessen();
      this.dialogSichtbar.set(true);
    }
  }

  warnungSchliessen(): void {
    this.warnungSichtbar.set(false);
  }

  abschliessen(): void {
    const d = this.details();
    if (!d) return;
    this.dialogSichtbar.set(false);
    this.warnungSichtbar.set(false);
    this.dfService.abschliessen(d.id).subscribe({
      next: () => {
        this.details.set({ ...d, status: 'ABGESCHLOSSEN' });
      },
      error: () => {
        this.fehler.set('Schätzung konnte nicht abgeschlossen werden.');
      },
    });
  }

  wiedereroeffnen(): void {
    const d = this.details();
    if (!d) return;
    this.dfService.wiedereroeffnen(d.id).subscribe({
      next: () => {
        this.details.set({ ...d, status: 'IN_BEARBEITUNG' });
      },
      error: () => {
        this.fehler.set('Schätzung konnte nicht wiedereröffnet werden.');
      },
    });
  }

  onDialogBestaetigt(): void {
    this.dialogAktion?.();
  }

  dialogSchliessen(): void {
    this.dialogSichtbar.set(false);
    this.dialogAktion = null;
  }
}
