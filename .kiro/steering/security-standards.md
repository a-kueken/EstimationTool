# Security Standards

## Dependency-Vulnerability-Management (Snyk)

Snyk-Meldungen im Problems-Tab der IDE sind verbindlich und müssen bei jeder Dependency-Änderung geprüft werden.

### Vorgehen

1. Nach jeder Änderung an `pom.xml` (oder anderen Build-Dateien) die Diagnostics via `getDiagnostics` prüfen.
2. Für jede gemeldete Vulnerability prüfen, ob ein Fix verfügbar ist ("Upgrade to …").
3. Wenn ein Fix verfügbar ist: Dependency auf die empfohlene Version upgraden und erneut testen.
4. Wenn kein Fix verfügbar ist ("No remediation advice available"): Meldung dokumentieren und akzeptieren — es gibt nichts, was wir tun können.
5. Iterieren, bis nur noch Meldungen ohne verfügbaren Fix übrig bleiben.

### Regeln

- Dependency-Upgrades dürfen niemals ignoriert werden, solange ein Fix existiert.
- Transitive Dependencies mit bekannten Vulnerabilities über `<properties>` oder `<dependencyManagement>` auf sichere Versionen pinnen.
- Nach jedem Upgrade sicherstellen, dass alle Tests weiterhin bestehen.
- Keine neuen Dependencies einführen, die bereits bekannte, behebbare Vulnerabilities haben.
