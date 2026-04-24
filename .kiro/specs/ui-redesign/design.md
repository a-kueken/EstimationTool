# Design-Dokument – UI-Redesign

## Übersicht

Dieses Design-Dokument beschreibt die technische Umsetzung des Frontend-Redesigns für das Schätztool. Das bestehende Angular 21 Frontend wird visuell überarbeitet, um das Design des React-Klick-Dummys (`Claude Design/`) zu übernehmen. Die Backend-Services, API-Anbindung und bestehende Datenmodelle bleiben vollständig unverändert.

### Kernentscheidungen

- **Framework**: Angular 21 wird beibehalten (kein Framework-Wechsel)
- **Komponentenarchitektur**: Standalone-Komponenten mit Angular Signals
- **Styling**: SCSS mit CSS Custom Properties (Design-Tokens), Inline-Styles nur in Shared Components wo nötig
- **Schriftarten**: Wechsel von Inter/Segoe UI auf DM Sans (primär) und DM Mono (numerische Werte)
- **Neue Screens**: Estimator-View und Consolidation-View als eigenständige Routen
- **Bestehende Services**: Alle `core/services/` bleiben unverändert – nur die Presentation-Schicht wird angepasst

### Scope-Abgrenzung

| In Scope | Außer Scope |
|---|---|
| Shared UI-Komponentenbibliothek | Backend-API-Änderungen |
| Redesign aller bestehenden Screens | Neue Backend-Endpunkte |
| Zwei neue Screens (Estimator-View, Consolidation-View) | Datenbankänderungen |
| Topbar mit Breadcrumb-Navigation | Authentifizierungslogik |
| Responsive Verhalten (360px–1920px) | Geschäftslogik-Änderungen |
| Barrierefreiheit (ARIA, Keyboard-Navigation) | E-Mail-Versand |

## Architektur

### Komponentenhierarchie

```mermaid
graph TD
    A[AppComponent] --> B[Topbar]
    A --> C[Router Outlet]
    C --> D[LoginScreen]
    C --> E[DashboardScreen]
    C --> F[ProjectDetailScreen]
    C --> G[EstimationDetailScreen]
    C --> H[EstimatorView]
    C --> I[ConsolidationView]
    C --> J[InviteComponent]

    subgraph "Shared UI Components"
        B
        K[Badge]
        L[Button]
        M[Input / Textarea / NumericInput]
        N[Field]
        O[Modal]
        P[ConfirmDialog]
        Q[Card]
        R[Tabs]
        S[ProgressBar]
        T[Banner]
        U[EmptyState]
    end

    E --> Q
    E --> K
    E --> O
    F --> Q
    F --> K
    F --> P
    G --> R
    G --> K
    G --> S
    G --> T
    H --> M
    H --> S
    H --> T
    I --> M
    I --> K
    I --> P
```

### Routing-Struktur

```mermaid
graph LR
    subgraph "Bestehende Routen (angepasst)"
        R1["/login"]
        R2["/projekte"]
        R3["/projekte/:projektId/schaetzanforderungen"]
        R4["/schaetzanforderungen/:id"]
        R5["/invite/:token"]
    end

    subgraph "Neue Routen"
        R6["/schaetzanforderungen/:id/schaetzer-ansicht"]
        R7["/schaetzanforderungen/:id/konsolidierung"]
    end

    R2 -->|"Projekt klicken"| R3
    R3 -->|"SA öffnen"| R4
    R4 -->|"Schätzer-Ansicht"| R6
    R4 -->|"Konsolidierung"| R7
```

### Verzeichnisstruktur (Änderungen)

```
frontend/src/
├── styles.scss                          # Erweitert: DM Sans/Mono, neue Tokens
├── app/
│   ├── shared/
│   │   └── components/
│   │       ├── topbar.component.ts          # NEU
│   │       ├── badge.component.ts           # NEU
│   │       ├── button.component.ts          # NEU
│   │       ├── input.component.ts           # NEU
│   │       ├── textarea.component.ts        # NEU
│   │       ├── numeric-input.component.ts   # NEU
│   │       ├── field.component.ts           # NEU
│   │       ├── modal.component.ts           # NEU
│   │       ├── confirm-dialog.component.ts  # NEU (ersetzt bestaetigungsdialog)
│   │       ├── card.component.ts            # NEU
│   │       ├── tabs.component.ts            # NEU
│   │       ├── progress-bar.component.ts    # NEU
│   │       ├── banner.component.ts          # NEU
│   │       └── empty-state.component.ts     # NEU
│   ├── features/
│   │   ├── auth/login/
│   │   │   └── login.component.ts           # REDESIGN
│   │   ├── projekte/
│   │   │   ├── projekte.component.ts        # REDESIGN → Dashboard
│   │   │   └── projekt-dialog.component.ts  # REDESIGN
│   │   ├── schaetzanforderungen/
│   │   │   ├── schaetzanforderungen.component.ts        # REDESIGN → Project Detail
│   │   │   ├── schaetzanforderung-detail.component.ts   # REDESIGN → Estimation Detail mit Tabs
│   │   │   ├── schaetzer-ansicht.component.ts           # NEU → Estimator View
│   │   │   ├── konsolidierung.component.ts              # NEU → Consolidation View
│   │   │   └── ...dialog-Komponenten                    # REDESIGN
│   │   └── invite/
│   │       └── invite.component.ts          # REDESIGN
│   └── app.routes.ts                        # ERWEITERT
```

## Komponenten und Schnittstellen

### Shared UI-Komponenten

#### BadgeComponent
```typescript
// Inputs
status: string          // 'Neu' | 'In Schätzung' | 'Geschätzt' | 'Abgeschlossen' | 'Offen' | 'In Bearbeitung'
small: boolean = false  // Kompakte Variante

// Farb-Mapping (aus STATUS_META des Klick-Dummys)
// Neu / Offen: #78909C
// In Schätzung / In Bearbeitung: #FFA000
// Geschätzt: #1CB4C6
// Abgeschlossen: #B2D34A
```

#### ButtonComponent
```typescript
// Inputs
variant: 'primary' | 'secondary' | 'ghost' | 'danger' | 'teal' | 'lime' | 'amber' = 'primary'
size: 'sm' | 'md' | 'lg' = 'md'
disabled: boolean = false
fullWidth: boolean = false

// Content Projection: <app-button>Label</app-button>
```

#### InputComponent / TextareaComponent / NumericInputComponent
```typescript
// Gemeinsame Inputs
value: string | number
placeholder: string
disabled: boolean = false

// Outputs
valueChange: EventEmitter<string | number>

// NumericInput-spezifisch
min: number = 0
step: number = 0.5
```

#### FieldComponent
```typescript
// Inputs
label: string
required: boolean = false
hint: string | undefined
// Content Projection für das Input-Element
```

#### ModalComponent
```typescript
// Inputs
title: string
width: number = 480

// Outputs
close: EventEmitter<void>

// Content Projection für den Body
```

#### ConfirmDialogComponent
```typescript
// Inputs
message: string
danger: boolean = false

// Outputs
confirm: EventEmitter<void>
cancel: EventEmitter<void>
```

#### TopbarComponent
```typescript
// Inputs
breadcrumbs: Array<{ label: string; route?: string[] }>
userName: string | undefined
minimal: boolean = false  // Für Invite/Estimator-Ansicht

// Outputs
logout: EventEmitter<void>
```

#### CardComponent
```typescript
// Inputs
clickable: boolean = false

// Outputs
cardClick: EventEmitter<void>

// Content Projection
```

#### TabsComponent
```typescript
// Inputs
tabs: Array<{ id: string; label: string }>
activeTab: string

// Outputs
tabChange: EventEmitter<string>
```

#### ProgressBarComponent
```typescript
// Inputs
value: number
total: number
color: string | undefined  // Override: automatisch lime/amber/tertiary
```

#### BannerComponent
```typescript
// Inputs
type: 'info' | 'warn' | 'success' | 'error' = 'info'

// Content Projection für die Nachricht
```

#### EmptyStateComponent
```typescript
// Inputs
icon: string = '○'
title: string
subtitle: string | undefined

// Content Projection für optionalen Action-Button
```

### Screen-Komponenten

#### LoginComponent (Redesign)
- Verwendet: Field, Input, Button
- Behält bestehende AuthService-Integration
- Neues Layout: Zentrierte Card mit Logo, Branding, Divider, Invite-Link-Hinweis, Footer

#### ProjekteComponent → Dashboard (Redesign)
- Verwendet: Topbar, Card, Badge, Modal, Field, Input, Textarea, EmptyState
- Neues Layout: Grid-Layout mit Projekt-Cards, Statistik-Subtitle, Dashed-Border-Tile
- Behält bestehende ProjektService-Integration

#### SchaetzanforderungenComponent → Project Detail (Redesign)
- Verwendet: Topbar, Card, Badge, Button, Modal, ConfirmDialog, EmptyState
- Neues Layout: Header-Card mit Projektinfo, sortierte SA-Liste mit Status-Badges
- Behält bestehende SchaetzanforderungService-Integration

#### SchaetzanforderungDetailComponent → Estimation Detail (Redesign)
- Verwendet: Topbar, Tabs, Card, Badge, Button, ProgressBar, Banner, Modal, ConfirmDialog, EmptyState
- Neues Layout: 3-Tab-Ansicht (Anforderungen, Schätzer, Status & Fortschritt)
- Kontextsensitive Action-Buttons basierend auf Status
- Behält bestehende SchaetzanforderungService-Integration

#### SchaetzerAnsichtComponent → Estimator View (NEU)
- Verwendet: Topbar (minimal), Card, NumericInput, Textarea, ProgressBar, Banner, Modal, Button
- Datenquelle: SchaetzdurchfuehrungService (bestehend)
- Layout: Gruppen mit Anforderungen, PT-Eingabe, Kommentar, Sticky Bottom-Bar
- Erfolgsscreen nach Abschluss

#### KonsolidierungComponent → Consolidation View (NEU)
- Verwendet: Topbar, Card, Badge, NumericInput, Banner, ConfirmDialog, Button
- Datenquelle: SchaetzanforderungService.konsolidierung() (bestehend)
- Layout: Tabelle pro Gruppe mit Schätzer-Spalten, Min/Ø/Max, Final-Spalte
- Gruppen- und Gesamtsummen

### Routing-Erweiterungen

```typescript
// Neue Routen in app.routes.ts
{
  path: 'schaetzanforderungen/:id/schaetzer-ansicht',
  canActivate: [authGuard],
  loadComponent: () =>
    import('./features/schaetzanforderungen/schaetzer-ansicht.component')
      .then(m => m.SchaetzerAnsichtComponent),
},
{
  path: 'schaetzanforderungen/:id/konsolidierung',
  canActivate: [authGuard],
  loadComponent: () =>
    import('./features/schaetzanforderungen/konsolidierung.component')
      .then(m => m.KonsolidierungComponent),
},
```

## Datenmodelle

Die bestehenden Datenmodelle aus den Services bleiben vollständig unverändert. Die UI-Komponenten arbeiten mit den existierenden Interfaces:

### Bestehende Interfaces (unverändert)

```typescript
// projekt.service.ts
interface Projekt { id, name, beschreibung, kunde, erstelltAm }
interface ProjektFormData { name, beschreibung, kunde }

// schaetzanforderung.service.ts
interface SchaetzanforderungUebersicht { id, bezeichnung, status, erstelltAm }
interface SchaetzanforderungDetail { id, bezeichnung, status, erstelltAm, gruppen, schaetzerEmails }
interface GruppeDetail { id, bezeichnung, beschreibung, reihenfolge, anforderungen }
interface AnforderungDetail { id, bezeichnung, beschreibung, reihenfolge, finalerWert }
interface SchaetzerStatusInfo { email, status, geschaetzteAnforderungen, gesamtAnforderungen }
interface KonsolidierungErgebnis { anforderungen: Record<string, AnforderungKonsolidierung> }
interface AnforderungKonsolidierung { bezeichnung, schaetzerWerte, minimum, maximum, mittelwert }

// schaetzdurchfuehrung.service.ts
interface SchaetzdurchfuehrungDetailsResponse { id, schaetzerEmail, status, schaetzanforderungBezeichnung, gruppen, schaetzpositionen }
```

### Neue UI-spezifische Interfaces

```typescript
// Breadcrumb-Navigation
interface BreadcrumbItem {
  label: string;
  route?: string[];  // undefined = nicht klickbar (aktueller Screen)
}

// Tab-Definition
interface TabDefinition {
  id: string;
  label: string;
}

// Status-Farb-Mapping
interface StatusMeta {
  label: string;
  color: string;
}

// Konsolidierungs-Tabellendaten (abgeleitet aus KonsolidierungErgebnis)
interface KonsolidierungZeile {
  anforderungId: string;
  bezeichnung: string;
  beschreibung: string;
  schaetzerWerte: Array<{ email: string; wert: number; kommentar: string | null }>;
  minimum: number;
  mittelwert: number;
  maximum: number;
  finalerWert: number | null;
}
```


## Correctness Properties

*Eine Property ist eine Eigenschaft oder ein Verhalten, das über alle gültigen Ausführungen eines Systems hinweg gelten sollte – im Wesentlichen eine formale Aussage darüber, was das System tun soll. Properties bilden die Brücke zwischen menschenlesbaren Spezifikationen und maschinenverifizierbaren Korrektheitsgarantien.*

### Property 1: Design-System-Komponenten-Stil-Mapping

*Für jede* gültige Status-Zeichenkette (Neu, In Schätzung, Geschätzt, Abgeschlossen, Offen, In Bearbeitung) soll die Badge-Komponente die korrekte Farbe gemäß STATUS_META zurückgeben. *Für jede* gültige Button-Variante (primary, secondary, ghost, danger, teal, lime, amber) sollen die korrekten Hintergrund-, Text- und Border-Eigenschaften angewendet werden. *Für jeden* gültigen Banner-Typ (info, warn, success, error) sollen das korrekte Icon und Farbschema angewendet werden.

**Validates: Requirements 2.1, 2.2, 2.11**

### Property 2: Field-Komponente Label-Rendering

*Für jede* beliebige Label-Zeichenkette und jeden Wert des Required-Flags soll die Field-Komponente das Label in Großbuchstaben rendern und den Required-Indikator (*) genau dann anzeigen, wenn required=true ist.

**Validates: Requirements 2.4**

### Property 3: Topbar Breadcrumb-Rendering

*Für jedes* beliebige Array von Breadcrumb-Elementen soll die Topbar jedes Label in der korrekten Reihenfolge rendern, wobei Elemente mit Route klickbar sind und das letzte Element nicht klickbar ist.

**Validates: Requirements 2.7**

### Property 4: Tabs Active-Indicator

*Für jedes* Array von Tab-Definitionen und jede gültige Active-Tab-ID soll genau ein Tab den aktiven Indikator (orangefarbener unterer Rand) haben, und dieser soll mit der aktiven ID übereinstimmen.

**Validates: Requirements 2.9**

### Property 5: ProgressBar Berechnung

*Für alle* Werte value und total mit 0 ≤ value ≤ total soll der berechnete Prozentsatz gleich round(value/total*100) sein (0 wenn total=0), und die Farbe soll lime bei 100%, amber bei teilweisem Fortschritt und tertiary bei 0% sein.

**Validates: Requirements 2.10**

### Property 6: Beschreibungs-Trunkierung

*Für jede* beliebige Beschreibungs-Zeichenkette soll die Anzeige auf der Projekt-Card bei mehr als 95 Zeichen auf 95 Zeichen mit angehängtem "…" gekürzt werden, und bei 95 oder weniger Zeichen vollständig angezeigt werden.

**Validates: Requirements 4.4**

### Property 7: SA-Listen-Sortierung nach Status-Priorität

*Für jede* beliebige Liste von Schätzanforderungen mit verschiedenen Status-Werten soll die sortierte Liste die Prioritätsreihenfolge einhalten: In Schätzung (0) > Geschätzt (1) > Neu (2) > Abgeschlossen (3).

**Validates: Requirements 5.3**

### Property 8: Status-abhängige UI-Steuerung

*Für jeden* gültigen Schätzanforderungs-Status (NEU, IN_SCHAETZUNG, GESCHAETZT, ABGESCHLOSSEN) soll die korrekte Menge von Action-Buttons angezeigt werden. Zusätzlich soll im Status NEU der "Schätzung starten"-Button genau dann aktiviert sein, wenn mindestens eine Gruppe mit mindestens einer Anforderung und mindestens ein Schätzer vorhanden sind.

**Validates: Requirements 6.2, 6.4**

### Property 9: Schätzer-Status-Zusammenfassung

*Für jede* beliebige Liste von Schätzer-Status-Einträgen sollen die Zusammenfassungs-Cards die korrekten Anzahlen für jede Status-Kategorie (Abgeschlossen, In Bearbeitung, Offen) anzeigen, wobei die Summe aller Kategorien gleich der Gesamtanzahl der Schätzer sein soll.

**Validates: Requirements 6.12**

### Property 10: PT-Summenberechnung

*Für jede* beliebige Menge von PT-Werten über Anforderungen und Gruppen hinweg soll die Gruppensumme gleich der Summe aller PT-Werte innerhalb der Gruppe sein, und der Gesamtaufwand soll gleich der Summe aller Gruppensummen sein.

**Validates: Requirements 7.4, 7.6**

### Property 11: Min/Ø/Max-Berechnung

*Für jedes* nicht-leere Array von Schätzer-PT-Werten für eine Anforderung soll Min gleich dem Minimum aller Werte sein, Ø gleich dem arithmetischen Mittel (gerundet auf eine Dezimalstelle), und Max gleich dem Maximum aller Werte.

**Validates: Requirements 8.3**

### Property 12: Konsolidierungs-Summen

*Für jede* beliebige Menge von finalen PT-Werten über Gruppen hinweg soll die Gruppengesamt-Summe gleich der Summe der finalen Werte innerhalb der Gruppe sein, und die Gesamtsumme soll gleich der Summe aller Gruppengesamt-Summen sein.

**Validates: Requirements 8.7**

### Property 13: Farbkontrast-Compliance

*Für jedes* im Design-System definierte Paar aus (Textfarbe, Hintergrundfarbe) soll das berechnete Kontrastverhältnis ≥ 4.5:1 für normalen Text und ≥ 3:1 für großen Text betragen.

**Validates: Requirements 11.4**

## Fehlerbehandlung

### API-Fehler

Alle bestehenden Fehlerbehandlungsmuster bleiben erhalten. Die Screens verwenden weiterhin die Signal-basierten `fehler()`-Signale:

| Fehlerfall | Verhalten |
|---|---|
| API nicht erreichbar | Fehlermeldung im Content-Bereich anzeigen |
| 401 Unauthorized | Weiterleitung zum Login-Screen |
| 404 Not Found | Fehlermeldung mit Zurück-Navigation |
| 410 Gone (Invite-Link) | Spezifische Fehlermeldung "Link abgelaufen" |
| Allgemeiner Fehler | Generische Fehlermeldung mit Retry-Hinweis |

### Formular-Validierung

| Komponente | Validierung |
|---|---|
| Login-Formular | E-Mail-Format, Pflichtfelder (bestehend via ReactiveFormsModule) |
| Projekt-Dialog | Name und Kunde als Pflichtfelder |
| SA-Dialog | Bezeichnung als Pflichtfeld |
| Gruppen-Dialog | Bezeichnung als Pflichtfeld |
| Anforderung-Dialog | Bezeichnung als Pflichtfeld |
| Schätzer-Eingabe | E-Mail-Format-Validierung |
| NumericInput | min=0, step=0.5 |

### Leere Zustände

Jeder Screen behandelt den leeren Zustand mit der EmptyState-Komponente:
- Dashboard ohne Projekte → EmptyState mit Erstellen-Button
- Project Detail ohne SAs → EmptyState mit Erstellen-Button
- Estimation Detail ohne Gruppen → EmptyState mit Hinweis
- Estimation Detail ohne Schätzer → Hinweistext

## Teststrategie

### Test-Framework und Reporting

- **Unit/Component Tests**: Vitest mit @analogjs/vitest-angular (oder Jest falls bereits konfiguriert)
- **Property-Based Tests**: fast-check Bibliothek für TypeScript
- **Reporting**: Allure Report (gemäß Projekt-Standards)
- **Allure-Konfiguration**: `allure-results/` Verzeichnis, Allure-Annotationen für Suite/Feature/Severity

### Dual-Testing-Ansatz

#### Property-Based Tests (Correctness Properties)

Jede der 13 Correctness Properties wird als eigenständiger Property-Based Test implementiert:

- **Bibliothek**: fast-check
- **Minimum Iterationen**: 100 pro Property-Test
- **Tag-Format**: `Feature: ui-redesign, Property {number}: {property_text}`
- **Fokus**: Reine Funktionen und Berechnungslogik

Beispiel-Struktur:
```typescript
import fc from 'fast-check';

describe('Property 5: ProgressBar Berechnung', () => {
  // Feature: ui-redesign, Property 5: ProgressBar Berechnung
  it('berechnet Prozentsatz und Farbe korrekt für alle gültigen Werte', () => {
    fc.assert(
      fc.property(
        fc.nat(1000), // value
        fc.nat(1000), // total
        (value, total) => {
          const v = Math.min(value, total); // ensure value <= total
          const pct = total > 0 ? Math.round(v / total * 100) : 0;
          const color = pct === 100 ? 'lime' : pct > 0 ? 'amber' : 'tertiary';
          // Assert against component logic
          expect(berechneProgressBar(v, total)).toEqual({ pct, color });
        }
      ),
      { numRuns: 100 }
    );
  });
});
```

#### Unit Tests (Example-Based)

Für alle Akzeptanzkriterien, die als EXAMPLE klassifiziert wurden:

- **Login-Screen**: Rendering-Tests für Logo, Formular, Fehlermeldung, Loading-State
- **Dashboard**: Rendering-Tests für Grid, Cards, Modal, Navigation
- **Project Detail**: Rendering-Tests für Header-Card, SA-Liste, EmptyState
- **Estimation Detail**: Tab-Rendering, Dialog-Interaktionen
- **Estimator View**: Formular-Rendering, Submission-Flow, Erfolgsscreen
- **Consolidation View**: Tabellen-Rendering, Read-Only vs. Editierbar
- **Shared Components**: Strukturelle Tests für Modal, Card, EmptyState, ConfirmDialog

#### Smoke Tests

- CSS Custom Properties sind definiert
- Schriftarten DM Sans und DM Mono sind konfiguriert
- Border-Radius-Tokens haben korrekte Werte
- Neue Routen sind registriert

### Testorganisation

```
frontend/src/app/
├── shared/components/
│   ├── badge.component.spec.ts          # Property 1 (Badge-Teil)
│   ├── button.component.spec.ts         # Property 1 (Button-Teil)
│   ├── field.component.spec.ts          # Property 2
│   ├── topbar.component.spec.ts         # Property 3
│   ├── tabs.component.spec.ts           # Property 4
│   ├── progress-bar.component.spec.ts   # Property 5
│   ├── banner.component.spec.ts         # Property 1 (Banner-Teil)
│   └── ...weitere Komponenten-Tests
├── features/
│   ├── projekte/
│   │   └── projekte.component.spec.ts   # Property 6, 7 + Example-Tests
│   ├── schaetzanforderungen/
│   │   ├── schaetzanforderung-detail.component.spec.ts  # Property 8, 9
│   │   ├── schaetzer-ansicht.component.spec.ts          # Property 10
│   │   └── konsolidierung.component.spec.ts             # Property 11, 12
│   └── ...
└── design-system.spec.ts               # Property 13 (Farbkontrast) + Smoke Tests
```
