# Implementierungsplan: Schätztool

## Übersicht

Schrittweise Implementierung des Schätztools als Spring Boot 3.x / Angular 18+ Anwendung mit SQLite, basierend auf DDD und Hexagonaler Architektur. Die Tasks folgen einem **Test-First-Ansatz**: Bei jedem Task werden zuerst die Tests geschrieben, danach die Implementierung, die die Tests zum Bestehen bringt. Die Struktur ist nach Bounded Contexts und Schichten organisiert, wobei die Domain-Schicht zuerst implementiert wird, gefolgt von Application, Infrastructure und Presentation.

## Tasks

- [x  ] 1. Projekt-Setup und Grundstruktur
  - [x] 1.1 Maven-Projekt mit Spring Boot 3.x, Java 21 initialisieren
    - `pom.xml` mit allen Abhängigkeiten: Spring Boot Starter Web, Spring Data JPA, Spring Security, Spring Mail, hibernate-community-dialects (SQLite), Apache POI, jqwik, JUnit 5, Allure Report, ArchUnit
    - Paketstruktur anlegen: `com.schaetztool.projekt`, `com.schaetztool.schaetzanforderung`, `com.schaetztool.identitaet` — jeweils mit `domain/model`, `domain/event`, `domain/repository`, `application/port/in`, `application/port/out`, `application/service`, `infrastructure/persistence`, `infrastructure/adapter`, `presentation/api`
    - `application.yml` mit SQLite-Konfiguration, Spring Mail Platzhalter, Server-Port
    - Allure-Reporting in Maven konfigurieren (allure-maven Plugin, allure-results Verzeichnis)
    - `.gitignore` mit `allure-results/` und `allure-report/`
    - _Requirements: alle_

  - [x] 1.2 Angular-Frontend-Projekt initialisieren
    - Angular 18+ Projekt im `frontend/` Verzeichnis erstellen
    - Globale CSS-Variablen für die dunkle Farbpalette definieren (`#12161C`, `#192332`, `#FF682D`, `#FFA000`, `#1CB4C6`, `#B2D34A`, `#513D69`, `#FF232F`)
    - Grundlegendes App-Routing-Modul anlegen
    - HTTP-Interceptor für Authentifizierung vorbereiten
    - _Requirements: alle_

  - [x] 1.3 Basis-Fehlerbehandlung implementieren
    - `SchaetztoolDomainException` als abstrakte Basis-Exception in `schaetzanforderung/domain/model`
    - Spezifische Exceptions: `ProjektNichtGefundenException`, `ProjektZugriffVerweigertException`, `SchaetzanforderungNichtGefundenException`, `UngueltigerStatusuebergangException`, `SchaetzanforderungAbgeschlossenException`, `SchaetzdurchfuehrungNichtGefundenException`, `SchaetzdurchfuehrungArchiviertException`, `SchaetzdurchfuehrungZugriffVerweigertException`, `InviteLinkAbgelaufenException`, `InviteLinkUngueltigException`, `UngueltigeEingabeException`
    - `GlobalExceptionHandler` (`@ControllerAdvice`) mit HTTP-Fehlermapping (404, 403, 409, 410, 400)
    - `ErrorResponse`-Record mit `fehlerCode`, `nachricht`, `zeitpunkt`
    - _Requirements: 10.2, 10.3, 10.4, 12.2_

- [x] 2. Checkpoint — Projektstruktur validieren
  - Sicherstellen, dass das Maven-Projekt kompiliert, alle Pakete angelegt sind und ArchUnit-Tests (sofern vorhanden) bestehen. Bei Fragen den Benutzer konsultieren.

- [x] 3. Bounded Context: Projekt — Domain & Application
  - [x] 3.1 Unit-Tests für Projekt-Domain-Modell schreiben
    - Tests für Projekt-Erstellung mit Name, Beschreibung, Kunde
    - Tests für Bearbeitung mit Validierung
    - Tests für `validiereZugehoerigkeit()` — wirft `ProjektZugriffVerweigertException` bei fremdem Projektmanager
    - Allure-Annotationen: `@Suite("Projekt Domain")`, `@Feature("Projektverwaltung")`
    - _Requirements: 1.1, 1.2, 1.4_

  - [x] 3.2 Projekt-Domain-Modell implementieren
    - `ProjektId` Value Object (Record mit UUID)
    - `Projekt` Aggregate Root mit Feldern: `id`, `name`, `beschreibung`, `kunde`, `projektmanagerId`, `erstelltAm`
    - Geschäftslogik: `bearbeiten(name, beschreibung, kunde)` mit Validierung, `validiereZugehoerigkeit(projektmanagerId)` wirft `ProjektZugriffVerweigertException`
    - `ProjektRepository` Interface in `domain/repository`
    - Alle Tests aus 3.1 müssen bestehen
    - _Requirements: 1.1, 1.2, 1.4, 10.4_

  - [x] 3.3 Unit-Tests für ProjektApplicationService schreiben
    - Tests mit gemockten Ports für alle Use Cases (Erstellen, Bearbeiten, Löschen, Abfragen)
    - Test für kaskadierendes Löschen aller zugehörigen Schätzanforderungen
    - Allure-Annotationen: `@Suite("Projekt Application")`, `@Feature("Projektverwaltung")`
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

  - [x] 3.4 Projekt-Application-Layer implementieren
    - Input Ports: `ProjektErstellenUseCase`, `ProjektBearbeitenUseCase`, `ProjektLoeschenUseCase`, `ProjekteAbfragenUseCase`
    - Output Port: `ProjektPersistenzPort`
    - Command-Records: `ProjektErstellenCommand`, `ProjektBearbeitenCommand`
    - `ProjektApplicationService` implementiert alle Input Ports, orchestriert Domain-Logik
    - Beim Löschen: kaskadierendes Löschen aller zugehörigen Schätzanforderungen über `SchaetzanforderungPersistenzPort`
    - Alle Tests aus 3.3 müssen bestehen
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

- [x] 4. Bounded Context: Schaetzanforderung — Domain-Modell (Value Objects)
  - [x] 4.1 Property-Tests für Value Objects schreiben (jqwik)
    - **Property 1: Personentage-Arithmetik ist konsistent** — Addition ist kommutativ, assoziativ, ZERO ist neutrales Element
    - **Validates: Requirements 5.4, 8.5**

  - [x] 4.2 Property-Test: Personentage lehnen ungültige Werte ab
    - **Property 2: Personentage lehnen ungültige Werte ab** — Negative und null-Werte werfen IllegalArgumentException
    - **Validates: Requirements 5.2, 8.2**

  - [x] 4.3 Property-Test: EmailAdresse-Normalisierung und -Validierung
    - **Property 3: EmailAdresse-Normalisierung und -Validierung** — Gültige Emails werden normalisiert, ungültige werfen Exception
    - **Validates: Requirements 4.1**

  - [x] 4.4 Property-Test: InviteLink-Ablauf nach 7 Tagen
    - **Property 4: InviteLink-Ablauf nach 7 Tagen** — `istAbgelaufen()` liefert korrekt true/false basierend auf Zeitdifferenz
    - **Validates: Requirements 12.3**

  - [x] 4.5 Value Objects implementieren
    - `SchaetzanforderungId`, `SchaetzdurchfuehrungId`, `AnforderungsgruppeId`, `AnforderungId` (Records mit UUID)
    - `Personentage` Record: BigDecimal-Wert, Validierung (nicht negativ, nicht null), `addieren()`, `ZERO`-Konstante, `Comparable`
    - `EmailAdresse` Record: Validierung per Regex, Normalisierung (lowercase, trim)
    - `InviteLinkToken` Record: Validierung (nicht leer)
    - `InviteLink` Record: Token, erstelltAm, gueltigkeitsdauer, `istAbgelaufen()`, `STANDARD_GUELTIGKEIT` (7 Tage)
    - `Schaetzposition` Value Object: Personentage wert, String kommentar (optional)
    - Alle Property-Tests aus 4.1–4.4 müssen bestehen
    - _Requirements: 4.1, 4.3, 5.2, 5.3, 12.3_

- [x] 5. Bounded Context: Schaetzanforderung — Domain-Modell (Aggregates)
  - [x] 5.1 Property-Test: Schätzanforderung-Statusübergänge schreiben
    - **Property 6: Schätzanforderung-Statusübergänge sind gültig** — Nur erlaubte Übergänge, ABGESCHLOSSEN akzeptiert keine Änderungen
    - **Validates: Requirements 2.1, 4.2, 7.1, 7.2, 8.3, 8.4**

  - [x] 5.2 Schaetzanforderung Aggregate Root implementieren
    - `SchaetzanforderungStatus` Enum: `NEU`, `IN_SCHAETZUNG`, `GESCHAETZT`, `ABGESCHLOSSEN`
    - `Anforderungsgruppe` Entity: id, bezeichnung, beschreibung (optional), reihenfolge, List<Anforderung>
    - `Anforderung` Entity: id, bezeichnung, beschreibung (optional), reihenfolge, finalerWert (nullable)
    - `Schaetzanforderung` Aggregate Root mit allen Feldern und Geschäftslogik:
      - `gruppeHinzufuegen()`, `gruppeEntfernen()`, `anforderungHinzufuegen()`, `anforderungEntfernen()`
      - `schaetzerHinzufuegen()`, `starten()` → liefert `SchaetzungGestartetEvent`
      - `aufGeschaetztSetzen()`, `abschliessen()`, `finaleWerteEintragen()`
      - `alleAnforderungen()`, `gesamtsummeFinaleWerte()`, `gruppensummenFinaleWerte()`
      - Statusübergangs-Validierung: NEU → IN_SCHAETZUNG → GESCHAETZT → ABGESCHLOSSEN
    - `SchaetzanforderungRepository` Interface
    - Property-Test aus 5.1 muss bestehen
    - _Requirements: 2.1, 2.2, 2.3, 3.1, 3.2, 3.3, 3.4, 4.1, 4.2, 7.1, 7.2, 8.2, 8.3, 8.4, 8.5_

  - [x] 5.3 Property-Test: Schätzdurchführung-Statusübergänge schreiben
    - **Property 7: Schätzdurchführung-Statusübergänge sind gültig** — Nur erlaubte Übergänge, ARCHIVIERT akzeptiert keine Änderungen
    - **Validates: Requirements 6.2, 6.4, 9.1, 9.3**

  - [x] 5.4 Property-Test: Summenberechnung schreiben
    - **Property 5: Summenberechnung ist korrekt** — Gruppensummen und Gesamtsumme stimmen für Schätzer- und finale Werte
    - **Validates: Requirements 5.4, 8.1, 8.5, 9.4, 13.3**

  - [x] 5.5 Property-Test: Immutabilität nach Abschluss schreiben
    - **Property 18: Immutabilität nach Abschluss** — Abgeschlossene/archivierte Objekte lehnen alle Änderungen ab
    - **Validates: Requirements 8.4, 9.1, 9.3**

  - [x] 5.6 Schaetzdurchfuehrung Aggregate Root implementieren
    - `SchaetzdurchfuehrungStatus` Enum: `OFFEN`, `IN_BEARBEITUNG`, `ABGESCHLOSSEN`, `ARCHIVIERT`
    - `Schaetzdurchfuehrung` Aggregate Root mit Geschäftslogik:
      - `schaetzwertEintragen()` — setzt Status auf IN_BEARBEITUNG wenn OFFEN
      - `abschliessen()`, `wiedereroeffnen()`, `archivieren()`, `forcedAbschliessen()`
      - `gesamtsumme()`, `gruppensummen()`, `anzahlGeschaetzterAnforderungen()`, `istVollstaendig()`
      - Statusübergangs-Validierung
    - `SchaetzdurchfuehrungRepository` Interface
    - Property-Tests aus 5.3, 5.4, 5.5 müssen bestehen
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 6.1, 6.2, 6.3, 6.4, 6.5, 9.1, 9.3_

- [x] 6. Domain Events implementieren
  - [x] 6.1 Domain Events und Event-Handling
    - `SchaetzungGestartetEvent` Record: schaetzanforderungId, schaetzerEmails, zeitpunkt
    - `AlleSchaetzungenAbgeschlossenEvent` Record: schaetzanforderungId, zeitpunkt
    - `SchaetzanforderungAbgeschlossenEvent` Record: schaetzanforderungId, zeitpunkt
    - Spring `ApplicationEventPublisher` Integration in Application Services
    - Event-Listener für automatische Aktionen (z.B. Schätzdurchführungen erstellen bei Start)
    - _Requirements: 4.2, 4.3, 7.1, 9.1_

- [x] 7. Checkpoint — Domain-Schicht validieren
  - Sicherstellen, dass alle Domain-Modelle, Value Objects, Events und Repository-Interfaces kompilieren. Alle Property-Tests und Unit-Tests bestehen. ArchUnit-Tests bestehen. Bei Fragen den Benutzer konsultieren.

- [x] 8. Bounded Context: Schaetzanforderung — Application Layer
  - [x] 8.1 Property-Test: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer
    - **Property 8: Starten erzeugt exakt eine Schätzdurchführung pro Schätzer** — N Emails → N Durchführungen mit eindeutigen Tokens
    - **Validates: Requirements 4.3**

  - [x] 8.2 Property-Test: Automatischer Statuswechsel auf "Geschätzt"
    - **Property 12: Automatischer Statuswechsel auf "Geschätzt"** — Status wechselt genau dann, wenn alle N Durchführungen abgeschlossen
    - **Validates: Requirements 7.1**

  - [x] 8.3 Property-Test: Forcierter Abschluss schließt alle Durchführungen
    - **Property 13: Forcierter Abschluss schließt alle Durchführungen** — Manuelles Setzen auf GESCHAETZT schließt alle Durchführungen
    - **Validates: Requirements 6.5, 7.2**

  - [x] 8.4 Property-Test: Konsolidierungsstatistik ist korrekt
    - **Property 15: Konsolidierungsstatistik ist korrekt** — Mittelwert, Min, Max korrekt berechnet, Mittelwert liegt zwischen Min und Max
    - **Validates: Requirements 8.1**

  - [x] 8.5 Property-Test: Vollständigkeitsprüfung
    - **Property 16: Vollständigkeitsprüfung der Schätzdurchführung** — `istVollstaendig()` genau dann true wenn K=N, Fortschritt K/N korrekt
    - **Validates: Requirements 6.1, 7.4**

  - [x] 8.6 Unit-Tests für Application Services schreiben
    - Tests für SchaetzanforderungApplicationService mit gemockten Ports: Erstellen, Bearbeiten, Löschen, Gruppen/Anforderungen verwalten, Schätzer zuweisen, Starten, Manuell abschließen, Finalisieren, Export
    - Tests für SchaetzdurchfuehrungApplicationService mit gemockten Ports: Schätzwert eintragen, Abschließen, Wiedereröffnen, Invite-Token-Validierung
    - Allure-Annotationen: `@Suite("Schaetzanforderung Application")`, `@Feature("Schätzprozess")`
    - _Requirements: 2.1-2.4, 4.1-4.5, 5.1-5.5, 6.1-6.5, 7.1-7.4, 8.1-8.5_

  - [x] 8.7 Schätzanforderung-Application-Services implementieren
    - Input Ports: `SchaetzanforderungErstellenUseCase`, `SchaetzungStartenUseCase`, `SchaetzungManuellAbschliessenUseCase`, `SchaetzungFinalisierenUseCase`, `SchaetzanforderungExportierenUseCase`
    - Input Ports: `AnforderungsgruppeVerwaltenUseCase`, `AnforderungVerwaltenUseCase`, `SchaetzerZuweisenUseCase`
    - Output Ports: `SchaetzanforderungPersistenzPort`, `SchaetzdurchfuehrungPersistenzPort`, `EmailVersandPort`, `ExcelExportPort`
    - Command-Records für alle Use Cases
    - `SchaetzanforderungApplicationService`: Erstellen, Bearbeiten, Löschen, Gruppen/Anforderungen verwalten, Schätzer zuweisen, Starten (erzeugt Schätzdurchführungen + publiziert Event), Manuell abschließen, Finalisieren, Abschließen, Export
    - Automatischer Statuswechsel auf GESCHAETZT wenn alle Durchführungen abgeschlossen
    - Alle Property-Tests aus 8.1–8.5 und Unit-Tests aus 8.6 müssen bestehen
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 3.1, 3.2, 3.3, 3.4, 4.1, 4.2, 4.3, 4.4, 4.5, 7.1, 7.2, 7.3, 7.4, 8.1, 8.2, 8.3, 8.4, 8.5, 13.1, 13.2, 13.3, 13.4, 13.5_

  - [x] 8.8 Schätzdurchführung-Application-Service implementieren
    - Input Ports: `SchaetzdurchfuehrungBearbeitenUseCase`, `SchaetzdurchfuehrungAbfragenUseCase`
    - `SchaetzdurchfuehrungApplicationService`: Schätzwert eintragen, Abschließen, Wiedereröffnen, Abfrage via Invite-Token
    - Invite-Link-Validierung (Ablauf prüfen, Token-Gültigkeit)
    - Alle relevanten Unit-Tests aus 8.6 müssen bestehen
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 6.1, 6.2, 6.3, 6.4, 12.1, 12.2, 12.3, 12.4, 12.5, 12.6_

- [x] 9. Bounded Context: Identitaet — Domain & Application
  - [x] 9.1 Unit-Tests für Identitaet-Domain und Application schreiben
    - Tests für Benutzer-Erstellung, Rollen-Validierung
    - Tests für AuthentifizierungApplicationService: Anmelden, Abmelden, ungültige Credentials
    - Allure-Annotationen: `@Suite("Identitaet Application")`, `@Feature("Authentifizierung")`
    - _Requirements: 10.1, 10.2, 10.3, 10.5_

  - [x] 9.2 Identitaet-Domain-Modell implementieren
    - `BenutzerId` Value Object (Record mit UUID)
    - `Rolle` Enum: `PROJEKTMANAGER`, `SCHAETZER`
    - `Benutzer` Aggregate Root: id, email (EmailAdresse), passwortHash, rolle, erstelltAm
    - `BenutzerRepository` Interface
    - _Requirements: 10.1, 10.3_

  - [x] 9.3 Identitaet-Application-Layer implementieren
    - Input Ports: `AnmeldenUseCase`, `AbmeldenUseCase`
    - Output Port: `BenutzerPersistenzPort`
    - `AuthentifizierungApplicationService`: Anmelden (Validierung, Session), Abmelden
    - Alle Tests aus 9.1 müssen bestehen
    - _Requirements: 10.1, 10.2, 10.5_

- [x] 10. Checkpoint — Application-Schicht validieren
  - Sicherstellen, dass alle Application Services, Ports und Commands kompilieren. Alle Tests bestehen. ArchUnit-Tests bestehen. Bei Fragen den Benutzer konsultieren.

- [x] 11. Infrastructure-Schicht: Persistenz
  - [x] 11.1 Property-Test: Kaskadierendes Löschen bewahrt referentielle Integrität
    - **Property 11: Kaskadierendes Löschen bewahrt referentielle Integrität** — Nach Löschen eines Projekts keine verwaisten Entitäten
    - **Validates: Requirements 1.3, 2.3, 3.4**

  - [x] 11.2 Property-Test: Schätzwert-Persistenz (Round-Trip)
    - **Property 14: Schätzwert-Persistenz (Round-Trip)** — Gespeicherte und geladene Werte sind identisch
    - **Validates: Requirements 5.2, 5.3, 12.6**

  - [x] 11.3 Integrationstests für Repositories schreiben
    - Tests mit eingebetteter SQLite-Datenbank für alle Repositories
    - CRUD-Operationen, kaskadierendes Löschen, Abfragen nach Projektmanager
    - Allure-Annotationen: `@Suite("Infrastructure Persistence")`, `@Severity(CRITICAL)`
    - _Requirements: 1.1-1.4, 2.1-2.4, 3.1-3.4_

  - [x] 11.4 JPA-Entities und Mapper für Bounded Context Projekt implementieren
    - `ProjektJpaEntity` mit JPA-Annotationen (@Entity, @Table, @Id, etc.)
    - `ProjektJpaMapper` für Konvertierung Domain ↔ JPA Entity
    - `JpaProjektRepository` implementiert `ProjektPersistenzPort` via Spring Data JPA
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

  - [x] 11.5 JPA-Entities und Mapper für Bounded Context Schaetzanforderung implementieren
    - `SchaetzanforderungJpaEntity`, `AnforderungsgruppeJpaEntity`, `AnforderungJpaEntity` mit JPA-Relationen (@OneToMany, Cascade)
    - `SchaetzdurchfuehrungJpaEntity`, `SchaetzpositionJpaEntity`
    - Mapper-Klassen für alle Entities (Domain ↔ JPA)
    - `JpaSchaetzanforderungRepository` implementiert `SchaetzanforderungPersistenzPort`
    - `JpaSchaetzdurchfuehrungRepository` implementiert `SchaetzdurchfuehrungPersistenzPort`
    - Kaskadierendes Löschen über JPA Cascade-Konfiguration
    - _Requirements: 1.3, 2.3, 3.4, 5.2, 5.3, 12.6_

  - [x] 11.6 JPA-Entities und Mapper für Bounded Context Identitaet implementieren
    - `BenutzerJpaEntity` mit JPA-Annotationen
    - `BenutzerJpaMapper` für Konvertierung Domain ↔ JPA Entity
    - `JpaBenutzerRepository` implementiert `BenutzerPersistenzPort`
    - Alle Property-Tests aus 11.1–11.2 und Integrationstests aus 11.3 müssen bestehen
    - _Requirements: 10.1_

- [x] 12. Infrastructure-Schicht: Adapter
  - [x] 12.1 Property-Test: Excel-Export enthält alle finalen Daten
    - **Property 17: Excel-Export enthält alle finalen Daten** — Exportierte Datei enthält alle Daten, korrekte Summen, korrekten Dateinamen
    - **Validates: Requirements 13.1, 13.2, 13.3, 13.5**

  - [x] 12.2 Integrationstests für E-Mail- und Excel-Adapter schreiben
    - E-Mail-Test mit GreenMail Mock-SMTP-Server
    - Excel-Export-Test: generierte Datei mit Apache POI lesen und validieren
    - Allure-Annotationen: `@Suite("Infrastructure Adapter")`, `@Feature("E-Mail/Excel")`
    - _Requirements: 4.4, 13.1-13.5_

  - [x] 12.3 E-Mail-Adapter implementieren
    - `SmtpEmailAdapter` implementiert `EmailVersandPort`
    - Spring `JavaMailSender` für Invite-Link-Versand
    - E-Mail-Template mit Projektname und Invite-Link-URL
    - Relevante Tests aus 12.2 müssen bestehen
    - _Requirements: 4.4_

  - [x] 12.4 Excel-Export-Adapter implementieren
    - `ApachePoiExcelAdapter` implementiert `ExcelExportPort`
    - `SchaetzanforderungExportDaten` DTO mit allen benötigten Daten
    - Excel-Datei mit Projektinformationen, Anforderungsgruppen, Anforderungen, finale Personentage
    - Gruppensummen und Gesamtsumme als Formeln/berechnete Werte
    - Dateiname: `{Projektname}_{Schaetzanforderungsbezeichnung}.xlsx`
    - Property-Test aus 12.1 und relevante Integrationstests aus 12.2 müssen bestehen
    - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.5_

- [x] 13. Checkpoint — Infrastructure-Schicht validieren
  - Sicherstellen, dass alle Repositories, Adapter und JPA-Entities korrekt funktionieren. Alle Tests bestehen. ArchUnit-Tests bestehen. Bei Fragen den Benutzer konsultieren.

- [x] 14. Spring Security Konfiguration
  - [x] 14.1 Property-Test: Datenisolation zwischen Projektmanagern
    - **Property 9: Datenisolation zwischen Projektmanagern** — PM A sieht nur eigene Projekte, Zugriff auf Ressourcen von PM B wird verweigert
    - **Validates: Requirements 1.4, 2.4, 10.4**

  - [x] 14.2 Property-Test: Schätzer-Isolation
    - **Property 10: Schätzer-Isolation** — Schätzer A kann nur eigene Durchführung sehen, Zugriff auf Schätzer B verweigert
    - **Validates: Requirements 5.5**

  - [x] 14.3 Security-Konfiguration implementieren
    - `SecurityConfig` mit Spring Security: Session-basierte Authentifizierung
    - Passwort-Hashing mit BCrypt
    - Öffentliche Endpunkte: `/api/auth/anmelden`, `/api/invite/{token}`
    - Geschützte Endpunkte: alle anderen `/api/**`
    - Rollenbasierte Autorisierung: PROJEKTMANAGER für Projekt-/Schätzanforderungs-Verwaltung
    - Property-Tests aus 14.1 und 14.2 müssen bestehen
    - _Requirements: 10.1, 10.2, 10.3, 10.5, 12.1_

- [x] 15. Presentation-Schicht: REST-API
  - [x] 15.1 API-Integrationstests mit MockMvc schreiben
    - Tests für alle Controller-Endpunkte mit `@WebMvcTest`
    - Authentifizierungs- und Autorisierungstests
    - Fehlerfall-Tests (404, 403, 409, 410, 400)
    - Allure-Annotationen: `@Suite("Presentation API")`, `@Severity(CRITICAL)`
    - _Requirements: 1.1-1.4, 2.1-2.4, 4.1-4.5, 5.1-5.5, 10.1-10.5, 12.1-12.6_

  - [x] 15.2 ProjektController implementieren
    - `POST /api/projekte` — Projekt erstellen
    - `GET /api/projekte` — Eigene Projekte auflisten
    - `PUT /api/projekte/{id}` — Projekt bearbeiten
    - `DELETE /api/projekte/{id}` — Projekt löschen
    - Request/Response DTOs, Validierung mit Bean Validation
    - Relevante Tests aus 15.1 müssen bestehen
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

  - [x] 15.3 SchaetzanforderungController implementieren
    - `POST /api/projekte/{id}/schaetzanforderungen` — Schätzanforderung erstellen
    - `GET /api/projekte/{id}/schaetzanforderungen` — Schätzanforderungen auflisten
    - `PUT /api/schaetzanforderungen/{id}` — Bearbeiten
    - `DELETE /api/schaetzanforderungen/{id}` — Löschen
    - `POST /api/schaetzanforderungen/{id}/gruppen` — Anforderungsgruppe erstellen
    - `POST /api/schaetzanforderungen/{id}/gruppen/{gid}/anforderungen` — Anforderung erstellen
    - `POST /api/schaetzanforderungen/{id}/schaetzer` — Schätzer hinzufügen
    - `POST /api/schaetzanforderungen/{id}/starten` — Schätzung starten
    - `POST /api/schaetzanforderungen/{id}/manuell-abschliessen` — Manuell auf "Geschätzt"
    - `POST /api/schaetzanforderungen/{id}/finalisieren` — Finale Werte eintragen
    - `POST /api/schaetzanforderungen/{id}/abschliessen` — Abschließen
    - `GET /api/schaetzanforderungen/{id}/export` — Excel-Export
    - `GET /api/schaetzanforderungen/{id}/schaetzer-status` — Schätzer-Fortschritt
    - `GET /api/schaetzanforderungen/{id}/konsolidierung` — Konsolidierungsansicht
    - Relevante Tests aus 15.1 müssen bestehen
    - _Requirements: 2.1-2.4, 3.1-3.4, 4.1-4.5, 7.1-7.4, 8.1-8.5, 13.1-13.5_

  - [x] 15.4 SchaetzdurchfuehrungController implementieren
    - `GET /api/invite/{token}` — Schätzdurchführung via Invite-Link
    - `PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte` — Schätzwert eintragen
    - `POST /api/schaetzdurchfuehrungen/{id}/abschliessen` — Abschließen
    - `POST /api/schaetzdurchfuehrungen/{id}/wiedereroeffnen` — Wiedereröffnen
    - Relevante Tests aus 15.1 müssen bestehen
    - _Requirements: 5.1-5.5, 6.1-6.5, 12.1-12.6_

  - [x] 15.5 AuthController implementieren
    - `POST /api/auth/anmelden` — Anmelden
    - `POST /api/auth/abmelden` — Abmelden
    - Relevante Tests aus 15.1 müssen bestehen
    - _Requirements: 10.1, 10.5_

- [x] 16. Checkpoint — Backend validieren
  - Sicherstellen, dass alle REST-Endpunkte funktionieren, Security korrekt konfiguriert ist und alle Tests bestehen. ArchUnit-Tests bestehen. Bei Fragen den Benutzer konsultieren.

- [x] 17. Angular-Frontend: Authentifizierung & Projekt-Verwaltung
  - [x] 17.1 Auth-Modul implementieren
    - Login-Seite mit E-Mail/Passwort-Formular
    - AuthService für Anmelden/Abmelden API-Aufrufe
    - AuthGuard für geschützte Routen
    - HTTP-Interceptor für Session-Cookie-Handling
    - Dunkles Farbschema gemäß UI-Farbpalette
    - _Requirements: 10.1, 10.2, 10.5_

  - [x] 17.2 Projekt-Verwaltung UI implementieren
    - Projektliste mit Grundinformationen (Name, Kunde, Erstellungsdatum)
    - Projekt-Erstellen-Dialog (Name, Beschreibung, Kunde)
    - Projekt-Bearbeiten-Dialog
    - Projekt-Löschen mit Bestätigungsdialog
    - Dunkles Farbschema, Orange als primäre Aktionsfarbe
    - _Requirements: 1.1, 1.2, 1.3, 1.4_

- [x] 18. Angular-Frontend: Schätzanforderung-Verwaltung
  - [x] 18.1 Schätzanforderung-Verwaltung UI implementieren
    - Schätzanforderungsliste pro Projekt mit Status-Anzeige (Farbcodierung: Amber=In Schätzung, Lime=Abgeschlossen)
    - Erstellen/Bearbeiten/Löschen von Schätzanforderungen
    - Anforderungsgruppen und Anforderungen verwalten (hierarchische Darstellung)
    - Schätzer-E-Mail-Adressen hinzufügen
    - Schätzung starten Button
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 3.1, 3.2, 3.3, 3.4, 4.1, 4.2_

  - [x] 18.2 Schätzer-Status und Konsolidierung UI implementieren
    - Schätzer-Fortschrittsübersicht (E-Mail, Status, Anzahl geschätzter Anforderungen)
    - Konsolidierungsansicht: alle Schätzerwerte, Kommentare, Mittelwert, Min, Max pro Anforderung
    - Finale Werte eintragen (Eingabefelder pro Anforderung)
    - Gruppensummen und Gesamtsumme Anzeige
    - Manuell abschließen und Finalisieren Buttons
    - _Requirements: 4.5, 7.1, 7.2, 7.3, 7.4, 8.1, 8.2, 8.3, 8.4, 8.5_

  - [x] 18.3 Excel-Export UI implementieren
    - Export-Button bei abgeschlossenen Schätzanforderungen
    - Download der generierten Excel-Datei
    - _Requirements: 13.1, 13.4_

- [x] 19. Angular-Frontend: Schätzdurchführung (Schätzer-Ansicht)
  - [x] 19.1 Invite-Link-Zugang und Schätzansicht implementieren
    - Route für `/invite/{token}` — Direktzugang ohne Login
    - Anzeige aller Anforderungsgruppen und Anforderungen
    - Personentage-Eingabefelder pro Anforderung
    - Optionale Kommentar-Felder pro Anforderung
    - Gruppensummen und Gesamtsumme (live berechnet)
    - Abschließen-Button mit Warnung bei unvollständigen Schätzungen
    - Wiedereröffnen-Button bei abgeschlossener Durchführung
    - Archivansicht (schreibgeschützt) bei finalisierter Schätzanforderung
    - Fehlermeldung bei ungültigem/abgelaufenem Invite-Link
    - Dunkles Farbschema gemäß UI-Farbpalette
    - _Requirements: 5.1, 5.2, 5.3, 5.4, 6.1, 6.2, 6.3, 6.4, 9.2, 9.4, 12.1, 12.2, 12.3, 12.4, 12.5, 12.6_

- [x] 20. Checkpoint — Frontend validieren
  - Sicherstellen, dass alle Angular-Komponenten korrekt rendern, API-Aufrufe funktionieren und die Farbpalette konsistent angewendet ist. Bei Fragen den Benutzer konsultieren.

- [x] 21. Integration: Frontend in Spring Boot einbetten
  - [x] 21.1 Build-Integration konfigurieren
    - Maven-Plugin für Angular-Build (`frontend-maven-plugin` oder ähnlich)
    - Angular-Build-Output nach `src/main/resources/static` kopieren
    - Spring Boot konfigurieren für SPA-Routing (alle nicht-API-Routen auf `index.html`)
    - _Requirements: alle (monolithisches Deployment)_

- [x] 22. Finaler Checkpoint — Gesamtsystem validieren
  - Sicherstellen, dass alle Tests bestehen (Unit, Property, Integration, ArchUnit). Backend und Frontend sind integriert. Alle MVP-Anforderungen (1-10, 12-13) sind abgedeckt. Bei Fragen den Benutzer konsultieren.

## Hinweise

- Alle Tasks folgen dem **Test-First-Ansatz**: Tests werden zuerst geschrieben, danach die Implementierung
- Test-Tasks sind **nicht optional** — sie sind integraler Bestandteil des Entwicklungsprozesses
- Jeder Task referenziert spezifische Anforderungen für Nachverfolgbarkeit
- Checkpoints stellen inkrementelle Validierung sicher
- Property-Tests validieren universelle Korrektheitseigenschaften aus dem Design-Dokument
- Unit-Tests validieren spezifische Beispiele und Edge Cases
- ArchUnit-Tests werden ausschließlich vom Benutzer definiert und dürfen niemals modifiziert werden
- Allure Reporting ist Pflicht für alle Tests
- Nur MVP-Anforderungen (1-10, 12-13) werden implementiert; Anforderungen 11, 14, 15 sind für zukünftige Erweiterungen vorgesehen