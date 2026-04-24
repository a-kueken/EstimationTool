# Design-Dokument: Schätztool

## Übersicht

Das Schätztool ist eine Webanwendung zur Verwaltung und Durchführung von Aufwandsschätzungen für IT-Projekte. Das System wird als **Spring Boot**-Anwendung (Java 21) mit **Angular**-Frontend, **SQLite** als MVP-Datenbank (austauschbar gegen PostgreSQL/MySQL) und **Maven** als Build-Tool umgesetzt.

Die Architektur folgt strikt den Prinzipien von **Domain-Driven Design (DDD)** und der **Hexagonalen Architektur** (Ports & Adapters). Die Domänenlogik bildet den Kern, umgeben von Application Services, die Use Cases orchestrieren, und Infrastruktur-/Präsentations-Adaptern für Persistenz, E-Mail-Versand, Excel-Export und REST-API.

### Technologie-Stack

| Komponente | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 3.x |
| Frontend | Angular 18+ |
| Datenbank | SQLite (MVP), austauschbar via Spring Data JPA |
| Build | Maven |
| ORM | Hibernate + SQLite-Dialekt (`hibernate-community-dialects`) |
| E-Mail | Spring Mail (JavaMailSender) |
| Excel-Export | Apache POI |
| Authentifizierung | Spring Security |
| API | REST (JSON) |
| Tests | JUnit 5, jqwik (Property-Based Testing), Allure Report |
| Architektur-Tests | ArchUnit |

### Design-Entscheidungen

1. **SQLite mit Austauschbarkeit**: Für den MVP wird SQLite als eingebettete Datenbank verwendet. Durch konsequente Nutzung von Spring Data JPA und Repository-Abstraktion ist ein späterer Wechsel zu PostgreSQL/MySQL nur eine Konfigurationsänderung. Der SQLite-Dialekt wird über `hibernate-community-dialects` bereitgestellt.

2. **Invite-Link ohne Registrierung**: Schätzer benötigen kein Benutzerkonto. Der Invite-Link enthält ein kryptographisch sicheres Token, das direkt auf eine Schätzdurchführung verweist. Dies vereinfacht den Onboarding-Prozess erheblich.

3. **Domain Events für Statusübergänge**: Statuswechsel der Schätzanforderung (Neu → In Schätzung → Geschätzt → Abgeschlossen) werden als Domain Events modelliert, um lose Kopplung zwischen Aggregates zu gewährleisten (z.B. automatisches Erstellen von Schätzdurchführungen beim Start).

4. **Monolithische Deployment-Einheit**: Backend und Frontend werden als einzelnes Deployment-Artefakt ausgeliefert (Angular-Build wird in Spring Boot eingebettet). Dies vereinfacht das MVP-Deployment.

## Architektur

### Bounded Contexts

Das System wird in drei Bounded Contexts aufgeteilt:

```mermaid
graph TB
    subgraph "Bounded Context: Projekt"
        P[Projekt Aggregate]
    end
    
    subgraph "Bounded Context: Schaetzanforderung"
        SA[Schätzanforderung Aggregate]
        SD[Schätzdurchführung Aggregate]
    end
    
    subgraph "Bounded Context: Identitaet"
        B[Benutzer Aggregate]
    end
    
    SA -->|referenziert| P
    SD -->|gehört zu| SA
    SA -->|erstellt von| B
    SD -->|zugewiesen an| B
```

1. **Projekt**: Verwaltung von IT-Projekten (Erstellen, Bearbeiten, Löschen, Auflisten).
2. **Schaetzanforderung**: Kerndomäne — Verwaltung von Schätzanforderungen, Anforderungsgruppen, Anforderungen, Schätzdurchführungen, Invite-Links und dem gesamten Schätzlebenszyklus inkl. Konsolidierung und Excel-Export.
3. **Identitaet**: Authentifizierung, Autorisierung, Benutzerverwaltung und Rollenzuweisung.

### Hexagonale Schichtung

```mermaid
graph LR
    subgraph Presentation
        API[REST Controller]
        UI[Angular Frontend]
    end
    
    subgraph Application
        AS[Application Services]
        PI[Input Ports]
        PO[Output Ports]
    end
    
    subgraph Domain
        AG[Aggregates]
        VO[Value Objects]
        DE[Domain Events]
        RI[Repository Interfaces]
    end
    
    subgraph Infrastructure
        REPO[JPA Repositories]
        MAIL[E-Mail Adapter]
        EXCEL[Excel Adapter]
    end
    
    UI --> API
    API --> PI
    PI --> AS
    AS --> AG
    AS --> PO
    PO -.-> REPO
    PO -.-> MAIL
    PO -.-> EXCEL
    RI -.-> REPO
```

### Paketstruktur

```
src/main/java/com/schaetztool/
  projekt/
    domain/
      model/          → Projekt (Aggregate Root)
      repository/     → ProjektRepository (Interface)
    application/
      port/in/        → ProjektErstellenUseCase, ProjektBearbeitenUseCase, ...
      port/out/       → ProjektPersistenzPort
      service/        → ProjektApplicationService
    infrastructure/
      persistence/    → JpaProjektRepository, ProjektJpaEntity
    presentation/
      api/            → ProjektController
  
  schaetzanforderung/
    domain/
      model/          → Schaetzanforderung, Anforderungsgruppe, Anforderung,
                        Schaetzdurchfuehrung, InviteLink, Personentage, ...
      event/          → SchaetzungGestartetEvent, SchaetzungAbgeschlossenEvent, ...
      repository/     → SchaetzanforderungRepository, SchaetzdurchfuehrungRepository
    application/
      port/in/        → SchaetzungStartenUseCase, SchaetzungFinalisierenUseCase, ...
      port/out/       → SchaetzanforderungPersistenzPort, EmailVersandPort, ExcelExportPort
      service/        → SchaetzanforderungApplicationService, SchaetzdurchfuehrungApplicationService
    infrastructure/
      persistence/    → JpaSchaetzanforderungRepository, ...
      adapter/        → SmtpEmailAdapter, ApachePoiExcelAdapter
    presentation/
      api/            → SchaetzanforderungController, SchaetzdurchfuehrungController
  
  identitaet/
    domain/
      model/          → Benutzer, Rolle
      repository/     → BenutzerRepository
    application/
      port/in/        → AnmeldenUseCase, ...
      port/out/       → BenutzerPersistenzPort
      service/        → AuthentifizierungApplicationService
    infrastructure/
      persistence/    → JpaBenutzerRepository
    presentation/
      api/            → AuthController
```

## Komponenten und Schnittstellen

### Bounded Context: Projekt

#### Input Ports (Use Cases)

```java
// port/in/ProjektErstellenUseCase.java
public interface ProjektErstellenUseCase {
    ProjektId erstellen(ProjektErstellenCommand command);
}

// port/in/ProjektBearbeitenUseCase.java
public interface ProjektBearbeitenUseCase {
    void bearbeiten(ProjektBearbeitenCommand command);
}

// port/in/ProjektLoeschenUseCase.java
public interface ProjektLoeschenUseCase {
    void loeschen(ProjektId projektId, BenutzerId projektmanagerId);
}

// port/in/ProjekteAbfragenUseCase.java
public interface ProjekteAbfragenUseCase {
    List<ProjektUebersicht> alleFuer(BenutzerId projektmanagerId);
}
```

#### Output Ports

```java
// port/out/ProjektPersistenzPort.java
public interface ProjektPersistenzPort {
    void speichern(Projekt projekt);
    Optional<Projekt> findeMitId(ProjektId id);
    List<Projekt> findeAlleFuerProjektmanager(BenutzerId projektmanagerId);
    void loeschen(ProjektId id);
}
```

### Bounded Context: Schaetzanforderung

#### Input Ports (Use Cases)

```java
// Schätzanforderung-Verwaltung
public interface SchaetzanforderungErstellenUseCase {
    SchaetzanforderungId erstellen(SchaetzanforderungErstellenCommand command);
}

public interface SchaetzungStartenUseCase {
    void starten(SchaetzanforderungId id, BenutzerId projektmanagerId);
}

public interface SchaetzungManuellAbschliessenUseCase {
    void manuellAbschliessen(SchaetzanforderungId id, BenutzerId projektmanagerId);
}

public interface SchaetzungFinalisierenUseCase {
    void finaleWerteEintragen(FinaleWerteCommand command);
    void abschliessen(SchaetzanforderungId id, BenutzerId projektmanagerId);
}

public interface SchaetzanforderungExportierenUseCase {
    byte[] alsExcelExportieren(SchaetzanforderungId id, BenutzerId projektmanagerId);
}

// Anforderungsstruktur
public interface AnforderungsgruppeVerwaltenUseCase {
    AnforderungsgruppeId gruppeErstellen(AnforderungsgruppeErstellenCommand command);
    void gruppeBearbeiten(AnforderungsgruppeBearbeitenCommand command);
    void gruppeLoeschen(AnforderungsgruppeId id);
}

public interface AnforderungVerwaltenUseCase {
    AnforderungId anforderungErstellen(AnforderungErstellenCommand command);
    void anforderungBearbeiten(AnforderungBearbeitenCommand command);
    void anforderungLoeschen(AnforderungId id);
}

// Schätzdurchführung
public interface SchaetzdurchfuehrungBearbeitenUseCase {
    void schaetzwertEintragen(SchaetzwertEintragenCommand command);
    void abschliessen(SchaetzdurchfuehrungId id);
    void wiedereroeffnen(SchaetzdurchfuehrungId id);
}

public interface SchaetzdurchfuehrungAbfragenUseCase {
    SchaetzdurchfuehrungDetails fuerInviteToken(InviteLinkToken token);
}

// Schätzer-Verwaltung
public interface SchaetzerZuweisenUseCase {
    void schaetzerHinzufuegen(SchaetzanforderungId id, List<EmailAdresse> emails);
}
```

#### Output Ports

```java
public interface SchaetzanforderungPersistenzPort {
    void speichern(Schaetzanforderung schaetzanforderung);
    Optional<Schaetzanforderung> findeMitId(SchaetzanforderungId id);
    List<Schaetzanforderung> findeAlleFuerProjekt(ProjektId projektId);
    void loeschen(SchaetzanforderungId id);
}

public interface SchaetzdurchfuehrungPersistenzPort {
    void speichern(Schaetzdurchfuehrung durchfuehrung);
    Optional<Schaetzdurchfuehrung> findeMitId(SchaetzdurchfuehrungId id);
    Optional<Schaetzdurchfuehrung> findeMitToken(InviteLinkToken token);
    List<Schaetzdurchfuehrung> findeAlleFuerSchaetzanforderung(SchaetzanforderungId id);
}

public interface EmailVersandPort {
    void inviteLinkVersenden(EmailAdresse empfaenger, InviteLink link, String projektName);
}

public interface ExcelExportPort {
    byte[] exportieren(SchaetzanforderungExportDaten daten);
}
```

### REST-API-Endpunkte

| Methode | Pfad | Beschreibung |
|---|---|---|
| POST | `/api/projekte` | Projekt erstellen |
| GET | `/api/projekte` | Eigene Projekte auflisten |
| PUT | `/api/projekte/{id}` | Projekt bearbeiten |
| DELETE | `/api/projekte/{id}` | Projekt löschen |
| POST | `/api/projekte/{id}/schaetzanforderungen` | Schätzanforderung erstellen |
| GET | `/api/projekte/{id}/schaetzanforderungen` | Schätzanforderungen auflisten |
| PUT | `/api/schaetzanforderungen/{id}` | Schätzanforderung bearbeiten |
| DELETE | `/api/schaetzanforderungen/{id}` | Schätzanforderung löschen |
| POST | `/api/schaetzanforderungen/{id}/gruppen` | Anforderungsgruppe erstellen |
| POST | `/api/schaetzanforderungen/{id}/gruppen/{gid}/anforderungen` | Anforderung erstellen |
| POST | `/api/schaetzanforderungen/{id}/schaetzer` | Schätzer hinzufügen |
| POST | `/api/schaetzanforderungen/{id}/starten` | Schätzung starten |
| POST | `/api/schaetzanforderungen/{id}/manuell-abschliessen` | Manuell auf "Geschätzt" setzen |
| POST | `/api/schaetzanforderungen/{id}/finalisieren` | Finale Werte eintragen |
| POST | `/api/schaetzanforderungen/{id}/abschliessen` | Schätzanforderung abschließen |
| GET | `/api/schaetzanforderungen/{id}/export` | Excel-Export |
| GET | `/api/schaetzanforderungen/{id}/schaetzer-status` | Schätzer-Fortschritt |
| GET | `/api/schaetzanforderungen/{id}/konsolidierung` | Konsolidierungsansicht |
| GET | `/api/invite/{token}` | Schätzdurchführung via Invite-Link |
| PUT | `/api/schaetzdurchfuehrungen/{id}/schaetzwerte` | Schätzwert eintragen |
| POST | `/api/schaetzdurchfuehrungen/{id}/abschliessen` | Schätzdurchführung abschließen |
| POST | `/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen` | Schätzdurchführung wiedereröffnen |
| POST | `/api/auth/anmelden` | Anmelden |
| POST | `/api/auth/abmelden` | Abmelden |

## Datenmodelle

### Domain-Modell

#### Bounded Context: Projekt

```java
// Aggregate Root
public class Projekt {
    private ProjektId id;
    private String name;
    private String beschreibung;
    private String kunde;
    private BenutzerId projektmanagerId;
    private LocalDateTime erstelltAm;
    
    // Geschäftslogik
    public void bearbeiten(String name, String beschreibung, String kunde) { ... }
    public void validiereZugehoerigkeit(BenutzerId projektmanagerId) { ... }
}

// Value Objects
public record ProjektId(UUID wert) {}
```

#### Bounded Context: Schaetzanforderung

```java
// Aggregate Root: Schaetzanforderung
public class Schaetzanforderung {
    private SchaetzanforderungId id;
    private ProjektId projektId;
    private BenutzerId projektmanagerId;
    private String bezeichnung;
    private SchaetzanforderungStatus status; // NEU, IN_SCHAETZUNG, GESCHAETZT, ABGESCHLOSSEN
    private LocalDateTime erstelltAm;
    private List<Anforderungsgruppe> gruppen;
    private List<EmailAdresse> schaetzerEmails;
    
    // Geschäftslogik
    public void gruppeHinzufuegen(Anforderungsgruppe gruppe) { ... }
    public void gruppeEntfernen(AnforderungsgruppeId gruppeId) { ... }
    public void anforderungHinzufuegen(AnforderungsgruppeId gruppeId, Anforderung anforderung) { ... }
    public void anforderungEntfernen(AnforderungId anforderungId) { ... }
    public void schaetzerHinzufuegen(List<EmailAdresse> emails) { ... }
    public SchaetzungGestartetEvent starten() { ... }
    public void aufGeschaetztSetzen() { ... }
    public void abschliessen() { ... }
    public void finaleWerteEintragen(Map<AnforderungId, Personentage> finaleWerte) { ... }
    public List<Anforderung> alleAnforderungen() { ... }
    public Personentage gesamtsummeFinaleWerte() { ... }
    public Map<AnforderungsgruppeId, Personentage> gruppensummenFinaleWerte() { ... }
}

// Entity (innerhalb Schaetzanforderung-Aggregate)
public class Anforderungsgruppe {
    private AnforderungsgruppeId id;
    private String bezeichnung;
    private String beschreibung; // optional
    private int reihenfolge;
    private List<Anforderung> anforderungen;
}

// Entity (innerhalb Anforderungsgruppe)
public class Anforderung {
    private AnforderungId id;
    private String bezeichnung;
    private String beschreibung; // optional
    private int reihenfolge;
    private Personentage finalerWert; // nullable, erst bei Finalisierung
}

// Aggregate Root: Schaetzdurchfuehrung
public class Schaetzdurchfuehrung {
    private SchaetzdurchfuehrungId id;
    private SchaetzanforderungId schaetzanforderungId;
    private EmailAdresse schaetzerEmail;
    private InviteLink inviteLink;
    private SchaetzdurchfuehrungStatus status; // OFFEN, IN_BEARBEITUNG, ABGESCHLOSSEN, ARCHIVIERT
    private Map<AnforderungId, Schaetzposition> schaetzpositionen;
    
    // Geschäftslogik
    public void schaetzwertEintragen(AnforderungId anforderungId, Personentage wert, String kommentar) { ... }
    public void abschliessen() { ... }
    public void wiedereroeffnen() { ... }
    public void archivieren() { ... }
    public void forcedAbschliessen() { ... }
    public Personentage gesamtsumme() { ... }
    public Map<AnforderungsgruppeId, Personentage> gruppensummen(Schaetzanforderung anforderung) { ... }
    public int anzahlGeschaetzterAnforderungen() { ... }
    public boolean istVollstaendig(int gesamtAnzahlAnforderungen) { ... }
}

// Value Object
public class Schaetzposition {
    private Personentage wert;
    private String kommentar; // optional
}
```

#### Value Objects

```java
public record SchaetzanforderungId(UUID wert) {}
public record SchaetzdurchfuehrungId(UUID wert) {}
public record AnforderungsgruppeId(UUID wert) {}
public record AnforderungId(UUID wert) {}
public record BenutzerId(UUID wert) {}

// Personentage: Maßeinheit für Aufwandsschätzungen
public record Personentage(BigDecimal wert) implements Comparable<Personentage> {
    public Personentage {
        if (wert == null || wert.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Personentage dürfen nicht negativ sein");
        }
    }
    public Personentage addieren(Personentage andere) {
        return new Personentage(this.wert.add(andere.wert));
    }
    public static Personentage ZERO = new Personentage(BigDecimal.ZERO);
}

// E-Mail-Adresse
public record EmailAdresse(String wert) {
    public EmailAdresse {
        if (wert == null || !wert.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Ungültige E-Mail-Adresse");
        }
        wert = wert.toLowerCase().trim();
    }
}

// Invite-Link
public record InviteLink(InviteLinkToken token, LocalDateTime erstelltAm, Duration gueltigkeitsdauer) {
    public static final Duration STANDARD_GUELTIGKEIT = Duration.ofDays(7);
    
    public boolean istAbgelaufen() {
        return LocalDateTime.now().isAfter(erstelltAm.plus(gueltigkeitsdauer));
    }
}

public record InviteLinkToken(String wert) {
    public InviteLinkToken {
        if (wert == null || wert.isBlank()) {
            throw new IllegalArgumentException("Token darf nicht leer sein");
        }
    }
}
```

#### Domain Events

```java
public record SchaetzungGestartetEvent(
    SchaetzanforderungId schaetzanforderungId,
    List<EmailAdresse> schaetzerEmails,
    LocalDateTime zeitpunkt
) {}

public record AlleSchaetzungenAbgeschlossenEvent(
    SchaetzanforderungId schaetzanforderungId,
    LocalDateTime zeitpunkt
) {}

public record SchaetzanforderungAbgeschlossenEvent(
    SchaetzanforderungId schaetzanforderungId,
    LocalDateTime zeitpunkt
) {}
```

#### Statusübergänge

```mermaid
stateDiagram-v2
    [*] --> NEU: Erstellen
    NEU --> IN_SCHAETZUNG: Starten
    IN_SCHAETZUNG --> GESCHAETZT: Alle abgeschlossen / Manuell
    GESCHAETZT --> ABGESCHLOSSEN: Finalisieren
    ABGESCHLOSSEN --> [*]
    
    state "Schätzdurchführung" as sd {
        [*] --> OFFEN: Erstellt
        OFFEN --> IN_BEARBEITUNG: Erster Wert
        IN_BEARBEITUNG --> SD_ABGESCHLOSSEN: Abschließen
        SD_ABGESCHLOSSEN --> IN_BEARBEITUNG: Wiedereröffnen
        SD_ABGESCHLOSSEN --> ARCHIVIERT: Finalisierung
        IN_BEARBEITUNG --> SD_ABGESCHLOSSEN: Forced
    }
```

### Persistenz-Modell (JPA Entities)

Die JPA-Entities befinden sich ausschließlich in der Infrastructure-Schicht und werden über Mapper in Domain-Objekte konvertiert.

```
projekt_jpa_entity
├── id (UUID, PK)
├── name (VARCHAR)
├── beschreibung (TEXT)
├── kunde (VARCHAR)
├── projektmanager_id (UUID, FK)
└── erstellt_am (TIMESTAMP)

schaetzanforderung_jpa_entity
├── id (UUID, PK)
├── projekt_id (UUID, FK)
├── projektmanager_id (UUID, FK)
├── bezeichnung (VARCHAR)
├── status (VARCHAR)
├── erstellt_am (TIMESTAMP)

anforderungsgruppe_jpa_entity
├── id (UUID, PK)
├── schaetzanforderung_id (UUID, FK)
├── bezeichnung (VARCHAR)
├── beschreibung (TEXT, nullable)
└── reihenfolge (INT)

anforderung_jpa_entity
├── id (UUID, PK)
├── anforderungsgruppe_id (UUID, FK)
├── bezeichnung (VARCHAR)
├── beschreibung (TEXT, nullable)
├── reihenfolge (INT)
└── finaler_wert (DECIMAL, nullable)

schaetzdurchfuehrung_jpa_entity
├── id (UUID, PK)
├── schaetzanforderung_id (UUID, FK)
├── schaetzer_email (VARCHAR)
├── invite_token (VARCHAR, UNIQUE)
├── invite_erstellt_am (TIMESTAMP)
├── status (VARCHAR)

schaetzposition_jpa_entity
├── id (UUID, PK)
├── schaetzdurchfuehrung_id (UUID, FK)
├── anforderung_id (UUID, FK)
├── wert (DECIMAL)
└── kommentar (TEXT, nullable)

benutzer_jpa_entity
├── id (UUID, PK)
├── email (VARCHAR, UNIQUE)
├── passwort_hash (VARCHAR)
├── rolle (VARCHAR)
└── erstellt_am (TIMESTAMP)
```


## Correctness Properties

*Eine Property ist eine Eigenschaft oder ein Verhalten, das über alle gültigen Ausführungen eines Systems hinweg gelten soll — im Wesentlichen eine formale Aussage darüber, was das System tun soll. Properties bilden die Brücke zwischen menschenlesbaren Spezifikationen und maschinenverifizierbaren Korrektheitsgarantien.*

### Property 1: Personentage-Arithmetik ist konsistent

*Für alle* gültigen Personentage-Werte a und b gilt: `a.addieren(b).wert` ist gleich `a.wert + b.wert`, und das Ergebnis ist ebenfalls ein gültiger Personentage-Wert (nicht negativ). Die Addition ist kommutativ und assoziativ. `Personentage.ZERO` ist das neutrale Element.

**Validates: Requirements 5.4, 8.5**

### Property 2: Personentage lehnen ungültige Werte ab

*Für alle* negativen BigDecimal-Werte und null-Werte gilt: Die Konstruktion eines Personentage-Objekts wirft eine IllegalArgumentException.

**Validates: Requirements 5.2, 8.2**

### Property 3: EmailAdresse-Normalisierung und -Validierung

*Für alle* gültigen E-Mail-Strings gilt: Die Konstruktion einer EmailAdresse normalisiert den Wert auf Kleinbuchstaben und trimmt Whitespace. *Für alle* ungültigen E-Mail-Strings (ohne @, ohne Domain, etc.) wirft die Konstruktion eine IllegalArgumentException.

**Validates: Requirements 4.1**

### Property 4: InviteLink-Ablauf nach 7 Tagen

*Für alle* InviteLinks und beliebige Zeitpunkte gilt: `istAbgelaufen()` liefert genau dann `true`, wenn die Differenz zwischen dem aktuellen Zeitpunkt und `erstelltAm` die `gueltigkeitsdauer` (Standard: 7 Tage) überschreitet.

**Validates: Requirements 12.3**

### Property 5: Summenberechnung ist korrekt (Gruppensummen und Gesamtsumme)

*Für alle* Schätzdurchführungen mit beliebig vielen Anforderungsgruppen und Anforderungen mit beliebigen gültigen Personentage-Werten gilt: Die Gruppensumme einer Gruppe ist gleich der Summe aller Personentage-Werte der Anforderungen in dieser Gruppe, und die Gesamtsumme ist gleich der Summe aller Gruppensummen. Dies gilt sowohl für Schätzer-Werte als auch für finale Werte.

**Validates: Requirements 5.4, 8.1, 8.5, 9.4, 13.3**

### Property 6: Schätzanforderung-Statusübergänge sind gültig

*Für alle* Schätzanforderungen gilt: Nur die folgenden Statusübergänge sind erlaubt: NEU → IN_SCHAETZUNG → GESCHAETZT → ABGESCHLOSSEN. Jeder andere Statusübergang wird abgelehnt. Eine Schätzanforderung im Status ABGESCHLOSSEN akzeptiert keine weiteren Zustandsänderungen.

**Validates: Requirements 2.1, 4.2, 7.1, 7.2, 8.3, 8.4**

### Property 7: Schätzdurchführung-Statusübergänge sind gültig

*Für alle* Schätzdurchführungen gilt: Nur die folgenden Statusübergänge sind erlaubt: OFFEN → IN_BEARBEITUNG → ABGESCHLOSSEN ↔ IN_BEARBEITUNG, sowie ABGESCHLOSSEN → ARCHIVIERT und IN_BEARBEITUNG → ABGESCHLOSSEN (forced). Eine archivierte Schätzdurchführung akzeptiert keine weiteren Zustandsänderungen.

**Validates: Requirements 6.2, 6.4, 9.1, 9.3**

### Property 8: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer

*Für alle* Schätzanforderungen mit N zugewiesenen Schätzer-E-Mail-Adressen gilt: Nach dem Starten existieren genau N Schätzdurchführungen, jede mit einem eindeutigen Invite-Link-Token und der korrekten Schätzer-E-Mail-Adresse.

**Validates: Requirements 4.3**

### Property 9: Datenisolation zwischen Projektmanagern

*Für alle* Paare von Projektmanagern A und B gilt: A kann nur Projekte und Schätzanforderungen sehen und bearbeiten, die A selbst erstellt hat. Zugriff auf Ressourcen von B wird verweigert.

**Validates: Requirements 1.4, 2.4, 10.4**

### Property 10: Schätzer-Isolation

*Für alle* Paare von Schätzern A und B innerhalb derselben Schätzanforderung gilt: A kann nur seine eigene Schätzdurchführung einsehen und bearbeiten. Zugriff auf die Schätzwerte von B wird verweigert.

**Validates: Requirements 5.5**

### Property 11: Kaskadierendes Löschen bewahrt referentielle Integrität

*Für alle* Projekte mit beliebig vielen Schätzanforderungen, Anforderungsgruppen, Anforderungen und Schätzdurchführungen gilt: Nach dem Löschen eines Projekts existieren keine verwaisten Schätzanforderungen, Gruppen, Anforderungen oder Durchführungen mehr, die auf dieses Projekt verweisen.

**Validates: Requirements 1.3, 2.3, 3.4**

### Property 12: Automatischer Statuswechsel auf "Geschätzt"

*Für alle* Schätzanforderungen mit N Schätzern gilt: Der Status wechselt genau dann automatisch auf GESCHAETZT, wenn alle N Schätzdurchführungen den Status ABGESCHLOSSEN haben. Solange mindestens eine Durchführung nicht abgeschlossen ist, bleibt der Status IN_SCHAETZUNG.

**Validates: Requirements 7.1**

### Property 13: Forcierter Abschluss schließt alle Durchführungen

*Für alle* Schätzanforderungen im Status IN_SCHAETZUNG mit beliebig vielen Schätzdurchführungen in beliebigen Status gilt: Nach einem manuellen Setzen auf GESCHAETZT haben alle zugehörigen Schätzdurchführungen den Status ABGESCHLOSSEN.

**Validates: Requirements 6.5, 7.2**

### Property 14: Schätzwert-Persistenz (Round-Trip)

*Für alle* gültigen Personentage-Werte und optionalen Kommentare gilt: Wenn ein Schätzer einen Wert für eine Anforderung einträgt und die Schätzdurchführung anschließend erneut lädt, sind der eingetragene Wert und der Kommentar identisch mit den ursprünglich eingegebenen Daten.

**Validates: Requirements 5.2, 5.3, 12.6**

### Property 15: Konsolidierungsstatistik ist korrekt

*Für alle* Schätzanforderungen im Status GESCHAETZT mit N Schätzern und M Anforderungen gilt: Für jede Anforderung sind Mittelwert, Minimum und Maximum korrekt über alle N Schätzwerte berechnet. Der Mittelwert liegt zwischen Minimum und Maximum (inklusiv).

**Validates: Requirements 8.1**

### Property 16: Vollständigkeitsprüfung der Schätzdurchführung

*Für alle* Schätzdurchführungen mit N Anforderungen und K eingetragenen Schätzwerten (K ≤ N) gilt: `istVollstaendig()` liefert genau dann `true`, wenn K = N. Der Fortschritt wird korrekt als K/N berechnet.

**Validates: Requirements 6.1, 7.4**

### Property 17: Excel-Export enthält alle finalen Daten

*Für alle* abgeschlossenen Schätzanforderungen mit beliebiger Struktur gilt: Die exportierte Excel-Datei enthält den Projektnamen, die Schätzanforderungsbezeichnung, alle Anforderungsgruppen mit ihren Anforderungen, die finalen Personentage-Werte, korrekte Gruppensummen und eine korrekte Gesamtsumme. Der Dateiname enthält Projekt- und Schätzanforderungsbezeichnung.

**Validates: Requirements 13.1, 13.2, 13.3, 13.5**

### Property 18: Immutabilität nach Abschluss

*Für alle* Schätzanforderungen im Status ABGESCHLOSSEN und alle zugehörigen archivierten Schätzdurchführungen gilt: Jeder Versuch einer Änderung (Bearbeiten, Löschen, Werte ändern, Status ändern) wird abgelehnt und der Zustand bleibt unverändert.

**Validates: Requirements 8.4, 9.1, 9.3**

## Fehlerbehandlung

### Domänenspezifische Exceptions

Alle Exceptions werden in der Domain-Schicht definiert und sind Teil der Ubiquitous Language:

```java
// Basis-Exception
public abstract class SchaetztoolDomainException extends RuntimeException {
    protected SchaetztoolDomainException(String message) { super(message); }
}

// Projekt
public class ProjektNichtGefundenException extends SchaetztoolDomainException { ... }
public class ProjektZugriffVerweigertException extends SchaetztoolDomainException { ... }

// Schätzanforderung
public class SchaetzanforderungNichtGefundenException extends SchaetztoolDomainException { ... }
public class UngueltigerStatusuebergangException extends SchaetztoolDomainException { ... }
public class SchaetzanforderungAbgeschlossenException extends SchaetztoolDomainException { ... }

// Schätzdurchführung
public class SchaetzdurchfuehrungNichtGefundenException extends SchaetztoolDomainException { ... }
public class SchaetzdurchfuehrungArchiviertException extends SchaetztoolDomainException { ... }
public class SchaetzdurchfuehrungZugriffVerweigertException extends SchaetztoolDomainException { ... }

// Invite-Link
public class InviteLinkAbgelaufenException extends SchaetztoolDomainException { ... }
public class InviteLinkUngueltigException extends SchaetztoolDomainException { ... }

// Validierung
public class UngueltigeEingabeException extends SchaetztoolDomainException { ... }
```

### Fehlerbehandlungsstrategie

| Schicht | Strategie |
|---|---|
| Domain | Wirft domänenspezifische Exceptions bei Invarianten-Verletzungen |
| Application | Fängt keine Domain-Exceptions, leitet sie durch |
| Infrastructure | Wandelt technische Exceptions (JPA, SMTP) in domänenspezifische um |
| Presentation | Globaler `@ControllerAdvice` mappt Domain-Exceptions auf HTTP-Statuscodes |

### HTTP-Fehlermapping

```java
@ControllerAdvice
public class GlobalExceptionHandler {
    // 404 Not Found
    @ExceptionHandler({ProjektNichtGefundenException.class, 
                        SchaetzanforderungNichtGefundenException.class,
                        SchaetzdurchfuehrungNichtGefundenException.class})
    → ResponseEntity<ErrorResponse> mit Status 404

    // 403 Forbidden
    @ExceptionHandler({ProjektZugriffVerweigertException.class,
                        SchaetzdurchfuehrungZugriffVerweigertException.class})
    → ResponseEntity<ErrorResponse> mit Status 403

    // 409 Conflict
    @ExceptionHandler({UngueltigerStatusuebergangException.class,
                        SchaetzanforderungAbgeschlossenException.class,
                        SchaetzdurchfuehrungArchiviertException.class})
    → ResponseEntity<ErrorResponse> mit Status 409

    // 410 Gone
    @ExceptionHandler(InviteLinkAbgelaufenException.class)
    → ResponseEntity<ErrorResponse> mit Status 410

    // 400 Bad Request
    @ExceptionHandler({UngueltigeEingabeException.class,
                        InviteLinkUngueltigException.class})
    → ResponseEntity<ErrorResponse> mit Status 400

    // 401 Unauthorized
    → Spring Security übernimmt Authentifizierungsfehler
}
```

### Fehler-Response-Format

```json
{
  "fehlerCode": "UNGUELTIGE_EINGABE",
  "nachricht": "Projektname darf nicht leer sein",
  "zeitpunkt": "2024-01-15T10:30:00Z"
}
```

## UI-Farbpalette

Das Angular-Frontend verwendet ein dunkles Farbschema mit folgender Palette:

| Farbe | Hex-Code | Verwendung |
|---|---|---|
| Primärer Hintergrund | `#12161C` | Haupthintergrund der Anwendung |
| Sekundärer Hintergrund | `#192332` | Karten, Panels, Seitenleisten |
| Primärtext | `#FFFFFF` | Überschriften, wichtige Inhalte |
| Sekundärtext | `#B0BEC5` | Beschreibungen, Labels |
| Tertiärtext | `#78909C` | Platzhalter, deaktivierte Elemente |
| Orange | `#FF682D` | Akzentfarbe 1 — Primäre Aktionen, CTAs |
| Amber | `#FFA000` | Akzentfarbe 2 — Warnungen, Status "In Schätzung" |
| Teal | `#1CB4C6` | Akzentfarbe 3 — Links, Info-Elemente |
| Lime | `#B2D34A` | Akzentfarbe 4 — Erfolg, Status "Abgeschlossen" |
| Purple | `#513D69` | Akzentfarbe 5 — Sekundäre Aktionen, Tags |
| Red | `#FF232F` | Akzentfarbe 6 — Fehler, Lösch-Aktionen |

## Testing-Strategie

### Dualer Testansatz

Das Schätztool verwendet einen dualen Testansatz aus Unit-Tests und Property-Based Tests, ergänzt durch Integrations- und Architektur-Tests.

### Property-Based Tests (jqwik)

Property-Based Tests validieren universelle Eigenschaften über viele generierte Eingaben. Jede Property aus dem Abschnitt "Correctness Properties" wird als einzelner jqwik-Test implementiert.

**Konfiguration:**
- Framework: **jqwik** (Java Property-Based Testing)
- Minimum **100 Iterationen** pro Property-Test
- Jeder Test referenziert die Design-Property im Kommentar
- Tag-Format: `Feature: schaetztool, Property {nummer}: {titel}`

**Fokus der Property-Tests:**
- Value Object-Validierung und -Arithmetik (Properties 1-4)
- Summenberechnungen und Statistik (Properties 5, 15)
- Statusübergänge und Zustandsmaschinen (Properties 6, 7, 12, 13)
- Datenisolation und Zugriffskontrolle (Properties 9, 10)
- Round-Trip-Persistenz (Property 14)
- Immutabilität (Property 18)

**Beispiel-Teststruktur:**

```java
@Property(tries = 100)
@Tag("Feature: schaetztool, Property 1: Personentage-Arithmetik ist konsistent")
void personentageAdditionIstKommutativ(
    @ForAll @BigRange(min = "0", max = "99999") BigDecimal a,
    @ForAll @BigRange(min = "0", max = "99999") BigDecimal b
) {
    var ptA = new Personentage(a);
    var ptB = new Personentage(b);
    assertThat(ptA.addieren(ptB)).isEqualTo(ptB.addieren(ptA));
}
```

### Unit-Tests (JUnit 5)

Unit-Tests decken spezifische Beispiele, Edge Cases und Fehlerbedingungen ab:

- Spezifische Statusübergänge (z.B. Starten einer Schätzung)
- Authentifizierungs-Szenarien (Anmelden, Abmelden)
- Fehlerfälle (ungültige Invite-Links, abgelaufene Token)
- Application Service-Orchestrierung mit gemockten Ports

### Integrationstests

- Repository-Tests mit eingebetteter SQLite-Datenbank
- E-Mail-Versand mit Mock-SMTP-Server (GreenMail)
- Excel-Export-Validierung (Apache POI liest generierte Datei)
- REST-API-Tests mit `@WebMvcTest` und MockMvc

### Architektur-Tests (ArchUnit)

ArchUnit-Tests erzwingen die architektonischen Constraints:

- Domain-Schicht hat keine Abhängigkeiten zu Framework-Code
- Application-Schicht hängt nur von Domain ab
- Keine direkten Abhängigkeiten zwischen Infrastructure und Presentation
- Framework-Annotationen nur in Infrastructure und Presentation

**ArchUnit-Tests werden ausschließlich vom Benutzer definiert und dürfen niemals modifiziert oder übersprungen werden.**

### Allure Reporting

Alle Tests (Unit, Property, Integration, ArchUnit) verwenden **Allure Report**:

- Allure-Ergebnisse werden in `allure-results/` geschrieben
- `allure-results/` und `allure-report/` sind in `.gitignore` eingetragen
- Tests verwenden `@allure.suite`, `@allure.feature`, `@allure.severity` Annotationen
- Komplexe Testflows nutzen `allure.step()` für lesbare Reports

### Teststruktur

```
src/test/java/com/schaetztool/
  projekt/
    domain/
      model/              → Projekt Unit-Tests
    application/
      service/            → ProjektApplicationService Tests
    infrastructure/
      persistence/        → JpaProjektRepository Integrationstests
    presentation/
      api/                → ProjektController API-Tests
  
  schaetzanforderung/
    domain/
      model/              → Schaetzanforderung, Schaetzdurchfuehrung Unit-Tests
      model/              → Value Object Property-Tests (jqwik)
    application/
      service/            → Application Service Tests
    infrastructure/
      persistence/        → Repository Integrationstests
      adapter/            → Excel-Export, E-Mail Integrationstests
    presentation/
      api/                → Controller API-Tests
  
  architektur/            → ArchUnit-Tests (nur vom Benutzer definiert)
```
