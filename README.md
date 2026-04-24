# Schätztool

Webanwendung zur Verwaltung und Durchführung von Aufwandsschätzungen für IT-Projekte.

## Voraussetzungen

- **Java 21** (JDK)
- **Maven** wird nicht separat benötigt — das Projekt enthält den Maven Wrapper (`./mvnw`)

## Projekt bauen

```bash
# Kompilieren (ohne Tests)
./mvnw compile

# Kompilieren + Tests ausführen + Allure Report generieren
./mvnw test

# Vollständiges Paket erstellen (JAR)
./mvnw package

# Paket erstellen ohne Tests
./mvnw package -DskipTests
```

## Tests ausführen

```bash
# Alle Tests (Unit, Property-Based, Integration)
./mvnw test

# Nur eine bestimmte Testklasse
./mvnw test -Dtest=ProjektApplicationServiceTest

# Nur Tests in einem bestimmten Paket
./mvnw test -Dtest="de.twinbait.schaetztool.projekt.**"
```

Die Tests verwenden eine **In-Memory SQLite-Datenbank** (`jdbc:sqlite::memory:`), sodass keine externe Datenbank benötigt wird.

## Allure Test-Report

Der Allure Report wird automatisch bei `./mvnw test` generiert. Die Ergebnisse landen in:

- `allure-results/` — Rohdaten der Testergebnisse
- `allure-report/` — Generierter HTML-Report

### Report im Browser öffnen

```bash
# Variante 1: Allure serve (startet einen lokalen Server und öffnet den Browser)
.allure/allure-2.30.0/bin/allure serve allure-results

# Variante 2: Report manuell öffnen
open allure-report/index.html
```

### Report manuell neu generieren

```bash
.allure/allure-2.30.0/bin/allure generate allure-results -o allure-report --clean
```

> Allure wird beim ersten `./mvnw test` automatisch nach `.allure/` heruntergeladen.

## Anwendung starten

```bash
./mvnw spring-boot:run
```

Die Anwendung startet auf **http://localhost:8080**.

### Datenbank

Im Produktivbetrieb wird eine **SQLite-Datei** (`schaetztool.db`) im Projektverzeichnis angelegt. Das Schema wird automatisch via Hibernate DDL erstellt/aktualisiert.

### E-Mail-Konfiguration

Für den Versand von Invite-Links werden folgende Umgebungsvariablen unterstützt:

| Variable | Default | Beschreibung |
|---|---|---|
| `MAIL_HOST` | `localhost` | SMTP-Server |
| `MAIL_PORT` | `1025` | SMTP-Port |
| `MAIL_USERNAME` | *(leer)* | SMTP-Benutzername |
| `MAIL_PASSWORD` | *(leer)* | SMTP-Passwort |
| `MAIL_SMTP_AUTH` | `false` | SMTP-Authentifizierung |
| `MAIL_SMTP_STARTTLS` | `false` | STARTTLS aktivieren |

Für lokale Entwicklung eignet sich [MailHog](https://github.com/mailhog/MailHog) oder [Mailpit](https://github.com/axllent/mailpit) als Mock-SMTP-Server.

## Technologie-Stack

| Komponente | Technologie |
|---|---|
| Backend | Java 21, Spring Boot 4.x |
| Datenbank | SQLite (austauschbar via Spring Data JPA) |
| Build | Maven (Wrapper enthalten) |
| E-Mail | Spring Mail |
| Excel-Export | Apache POI |
| Authentifizierung | Spring Security |
| Tests | JUnit 5, jqwik (Property-Based Testing) |
| Test-Reporting | Allure Report |
| Architektur-Tests | ArchUnit |

## Projektstruktur

Das Projekt folgt **Domain-Driven Design** mit **Hexagonaler Architektur**:

```
src/main/java/de/twinbait/schaetztool/
  projekt/                    # Bounded Context: Projektverwaltung
  schaetzanforderung/         # Bounded Context: Schätzprozess (Kerndomäne)
  identitaet/                 # Bounded Context: Authentifizierung
```

Jeder Bounded Context ist nach Schichten organisiert:

```
<bounded-context>/
  domain/model/               # Aggregates, Entities, Value Objects
  domain/event/               # Domain Events
  domain/repository/          # Repository-Interfaces
  application/port/in/        # Input Ports (Use Cases)
  application/port/out/       # Output Ports
  application/service/        # Application Services
  infrastructure/persistence/ # JPA Entities, Mapper, Repositories
  infrastructure/adapter/     # E-Mail, Excel-Export
  presentation/api/           # REST Controller
```
