---
inclusion: always
---

# Architektur-Standards

## Domain-Driven Design (DDD)

Alle fachlichen Konzepte werden nach DDD modelliert.

- Ubiquitous Language: Verwende durchgängig die Begriffe aus dem Glossar (Projekt, Schätzanforderung, Anforderungsgruppe, Anforderung, Schätzdurchführung, Schätzer, Projektmanager, Invite-Link, Personentage). Keine englischen Synonyme oder Abkürzungen für Domänenbegriffe.
- Aggregates: Jedes Aggregate kapselt seine Invarianten und stellt Konsistenz innerhalb seiner Grenzen sicher. Zugriff auf Entities innerhalb eines Aggregates erfolgt ausschließlich über die Aggregate-Root.
- Value Objects: Verwende Value Objects für Konzepte ohne eigene Identität (z. B. Personentage, E-Mail-Adresse, Invite-Link-Token). Value Objects sind immutable.
- Domain Events: Zustandsübergänge (z. B. Statuswechsel einer Schätzanforderung) werden als Domain Events modelliert, um lose Kopplung zwischen Aggregates zu ermöglichen.
- Repositories: Pro Aggregate-Root existiert genau ein Repository-Interface in der Domänenschicht.

## Hexagonale Architektur

Das System folgt dem Ports-and-Adapters-Muster mit strikter Abhängigkeitsrichtung von außen nach innen.

### Schichten

1. **Domain** (Kern): Entities, Value Objects, Aggregate Roots, Domain Events, Repository-Interfaces. Keine Abhängigkeiten zu Framework- oder Infrastruktur-Code.
2. **Application** (Use Cases): Application Services orchestrieren Domänenlogik. Ein Service pro Use Case oder eng zusammenhängende Use-Case-Gruppe. Definiert Input/Output Ports als Interfaces.
3. **Infrastructure** (Adapter): Implementierungen für Persistenz, E-Mail-Versand, externe APIs (z. B. Jira), Excel-Export. Adapter implementieren die Ports aus der Application-Schicht.
4. **Presentation** (Adapter): API-Controller, UI-Komponenten. Rufen ausschließlich Application Services auf.

### Abhängigkeitsregeln

- Domain hängt von nichts ab.
- Application hängt nur von Domain ab.
- Infrastructure und Presentation hängen von Application und Domain ab.
- Keine direkten Abhängigkeiten zwischen Infrastructure und Presentation.
- Framework-Annotationen (z. B. für DI, ORM) sind nur in Infrastructure- und Presentation-Schicht erlaubt, nicht in Domain oder Application.

### Paketstruktur

Organisiere Code nach Bounded Context, dann nach Schicht:

```
src/
  <bounded-context>/
    domain/
      model/
      event/
      repository/
    application/
      port/in/
      port/out/
      service/
    infrastructure/
      persistence/
      adapter/
    presentation/
      api/
```

## Allgemeine Regeln

- Geschäftslogik gehört ausschließlich in die Domain-Schicht, nicht in Services oder Controller.
- Application Services enthalten keine Geschäftsregeln, sondern koordinieren nur den Ablauf.
- Fehlerbehandlung: Domänenspezifische Exceptions in der Domain-Schicht definieren. Infrastruktur-Exceptions nicht in höhere Schichten durchreichen.
- Dependency Injection: Abhängigkeiten werden über Konstruktor-Injection bereitgestellt. Keine Service-Locator-Pattern.
- Kein Anemic Domain Model: Entities und Aggregates enthalten Verhalten, nicht nur Daten.
