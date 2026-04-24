# Invite-Link Session Loss Bugfix Design

## Overview

Schätzer, die über einen Invite-Link auf ihre Schätzdurchführung zugreifen, können zwar die Schätzmaske laden (öffentlicher `GET /api/invite/{token}`-Endpunkt), aber jede schreibende Aktion (Schätzwert eintragen, abschließen, wiedereröffnen) schlägt mit HTTP 401 fehl. Die Ursache: Der Invite-Endpunkt erstellt keine Session, und die schreibenden Endpunkte unter `/api/schaetzdurchfuehrungen/**` erfordern `.authenticated()` in der `SecurityConfig`. Der Fix führt einen Invite-Token-basierten Authentifizierungsmechanismus ein, der beim Aufruf des Invite-Endpunkts eine Session etabliert, sodass nachfolgende Schreiboperationen autorisiert sind — ohne die bestehende Sicherheitsarchitektur für authentifizierte Benutzer zu verändern.

## Glossary

- **Bug_Condition (C)**: Die Bedingung, die den Bug auslöst — ein Schätzer navigiert per Invite-Link zur Schätzmaske und führt anschließend eine schreibende Aktion aus (PUT schaetzwerte, POST abschliessen, POST wiedereroeffnen), ohne dass eine Session existiert
- **Property (P)**: Das gewünschte Verhalten — schreibende Aktionen nach Invite-Link-Zugang sollen erfolgreich verarbeitet werden, ohne 401 oder Redirect auf /login
- **Preservation**: Bestehende Session-basierte Authentifizierung für Projektmanager, 401-Verhalten für unautorisierte Zugriffe ohne Token, und Invite-Link-Validierung (400/410) müssen unverändert bleiben
- **SecurityConfig**: Die Spring Security Konfiguration in `identitaet/infrastructure/security/SecurityConfig.java`, die URL-basierte Autorisierungsregeln definiert
- **InviteTokenAuthenticationFilter**: Ein neuer Spring Security Filter, der im Invite-Flow eine authentifizierte Session auf Basis des validierten Invite-Tokens erstellt
- **SchaetzdurchfuehrungController**: Der Controller in `schaetzanforderung/presentation/api/`, der sowohl den öffentlichen Invite-Endpunkt als auch die geschützten Schreibendpunkte bereitstellt
- **Auth-Interceptor**: Der Angular `HttpInterceptorFn` in `core/interceptors/auth.interceptor.ts`, der bei 401-Responses auf `/login` umleitet

## Bug Details

### Bug Condition

Der Bug manifestiert sich, wenn ein Schätzer über einen Invite-Link (`/invite/:token`) auf die Schätzmaske zugreift und anschließend eine schreibende Aktion ausführt. Der `GET /api/invite/{token}`-Endpunkt ist als `permitAll()` konfiguriert und erstellt keine Session. Die nachfolgenden Endpunkte (`PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte`, `POST .../abschliessen`, `POST .../wiedereroeffnen`) erfordern `.authenticated()`, was ohne Session zu HTTP 401 führt. Der Frontend-Auth-Interceptor fängt den 401 ab und leitet auf `/login` um.

**Formal Specification:**
```
FUNCTION isBugCondition(request)
  INPUT: request of type HttpServletRequest
  OUTPUT: boolean
  
  RETURN request.session IS NULL OR NOT request.session.isAuthenticated()
         AND request.url MATCHES "/api/schaetzdurchfuehrungen/{id}/**"
         AND request.method IN ['PUT', 'POST']
         AND request.originatedFromInviteFlow == true
END FUNCTION
```

### Examples

- Schätzer öffnet `/invite/abc-123` → `GET /api/invite/abc-123` liefert 200 (OK). Schätzer gibt Schätzwert ein → `PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte` liefert 401 → Redirect auf `/login`
- Schätzer öffnet Invite-Link, schätzt alle Anforderungen, klickt "Abschließen" → `POST .../abschliessen` liefert 401 → Redirect auf `/login`
- Schätzer öffnet Invite-Link für eine abgeschlossene Schätzung, klickt "Wiedereröffnen" → `POST .../wiedereroeffnen` liefert 401 → Redirect auf `/login`
- Schätzer öffnet Invite-Link mit abgelaufenem Token → `GET /api/invite/{token}` liefert 410 (kein Bug, erwartetes Verhalten)

## Expected Behavior

### Preservation Requirements

**Unchanged Behaviors:**
- Authentifizierte Benutzer (Projektmanager) mit regulärer Session können weiterhin alle `/api/schaetzdurchfuehrungen/**`-Endpunkte nutzen
- Unautorisierte Zugriffe ohne gültigen Invite-Token auf geschützte Endpunkte erhalten weiterhin HTTP 401
- Der öffentliche Invite-Endpunkt `GET /api/invite/{token}` liefert weiterhin Schätzdurchführungsdetails für gültige Tokens
- Abgelaufene (410) und ungültige (400) Invite-Tokens werden weiterhin korrekt behandelt
- Projekt- und Schätzanforderungs-Endpunkte (`/api/projekte/**`, `/api/schaetzanforderungen/**`) erfordern weiterhin die Rolle PROJEKTMANAGER
- Der Frontend-Auth-Interceptor leitet bei 401 aus Nicht-Invite-Kontexten weiterhin auf `/login` um
- ArchUnit-Tests bleiben unverändert und bestehen weiterhin

**Scope:**
Alle Anfragen, die NICHT aus dem Invite-Flow stammen, sollen durch diesen Fix vollständig unberührt bleiben. Dies umfasst:
- Reguläre Session-basierte Authentifizierung für Projektmanager
- Alle `/api/projekte/**` und `/api/schaetzanforderungen/**`-Endpunkte
- Login/Logout-Flow
- Frontend-Routing mit `authGuard`

## Hypothesized Root Cause

Basierend auf der Analyse des Codes ist die Ursache eindeutig identifizierbar:

1. **Fehlende Session-Etablierung im Invite-Flow**: Der `GET /api/invite/{token}`-Endpunkt in `SchaetzdurchfuehrungController` ist als `permitAll()` konfiguriert. Spring Security erstellt für `permitAll()`-Endpunkte keine authentifizierte Session. Der Request wird ohne `SecurityContext`-Eintrag verarbeitet.

2. **Strikte Autorisierungsregel für Schreibendpunkte**: Die `SecurityConfig` definiert `.requestMatchers("/api/schaetzdurchfuehrungen/**").authenticated()`. Diese Regel gilt für ALLE Endpunkte unter diesem Pfad — einschließlich der Schreiboperationen, die vom Invite-Flow aus aufgerufen werden. Es gibt keine Differenzierung zwischen Session-authentifizierten Benutzern und Invite-Token-authentifizierten Schätzern.

3. **Frontend-Interceptor verstärkt das Problem**: Der `authInterceptor` in Angular fängt jeden HTTP 401 ab und leitet auf `/login` um — unabhängig davon, ob der Benutzer im Invite-Kontext ist. Es gibt keine Unterscheidung zwischen "Session abgelaufen" und "Invite-Flow ohne Session".

4. **Kein Token-Forwarding im Frontend**: Die `InviteComponent` speichert den Token nicht für nachfolgende Requests. Die `SchaetzdurchfuehrungService`-Methoden (`schaetzwertEintragen`, `abschliessen`, `wiedereroeffnen`) senden Requests ohne Token-Kontext.

## Correctness Properties

Property 1: Bug Condition - Invite-Flow Schreiboperationen erfolgreich

_For any_ HTTP-Request, bei dem ein Schätzer über einen gültigen Invite-Token eine Session etabliert hat und anschließend eine Schreiboperation auf `/api/schaetzdurchfuehrungen/{id}/schaetzwerte`, `.../abschliessen` oder `.../wiedereroeffnen` ausführt, SHALL das System die Anfrage erfolgreich verarbeiten (HTTP 200), ohne einen 401-Fehler zu liefern.

**Validates: Requirements 2.1, 2.2, 2.3**

Property 2: Preservation - Bestehende Sicherheitsregeln unverändert

_For any_ HTTP-Request, der NICHT aus dem Invite-Flow stammt (kein Invite-Token in der Session), SHALL das System exakt dasselbe Autorisierungsverhalten zeigen wie vor dem Fix: authentifizierte Benutzer erhalten Zugriff, unautorisierte Benutzer erhalten HTTP 401, und rollenbasierte Einschränkungen (PROJEKTMANAGER) bleiben bestehen.

**Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5, 3.6**

## Fix Implementation

### Changes Required

Angenommen, unsere Root-Cause-Analyse ist korrekt:

**File**: `src/main/java/de/twinbait/schaetztool/identitaet/infrastructure/security/InviteTokenAuthenticationFilter.java` (NEU)

**Neuer Filter**: `InviteTokenAuthenticationFilter extends OncePerRequestFilter`

**Spezifische Änderungen**:
1. **Neuen Security-Filter erstellen**: Ein `OncePerRequestFilter`, der auf `GET /api/invite/{token}`-Requests reagiert. Nach erfolgreicher Verarbeitung durch den Controller (Chain-Durchlauf) wird eine `InviteTokenAuthentication` im `SecurityContext` gesetzt und eine Session erstellt. Der Filter extrahiert den Token aus dem URL-Pfad, validiert ihn über den bestehenden `SchaetzdurchfuehrungAbfragenUseCase`, und erstellt bei Erfolg ein `Authentication`-Objekt mit einer Invite-spezifischen Authority (z.B. `ROLE_INVITE_SCHAETZER`).

2. **Neues Authentication-Objekt**: `InviteTokenAuthentication extends AbstractAuthenticationToken` — ein leichtgewichtiges Authentication-Objekt, das die Schaetzdurchfuehrungs-ID und Schätzer-E-Mail aus dem validierten Token enthält. Dieses wird im `SecurityContext` gespeichert und in der Session persistiert.

**File**: `src/main/java/de/twinbait/schaetztool/identitaet/infrastructure/security/SecurityConfig.java`

**Function**: `securityFilterChain`

**Spezifische Änderungen**:
3. **Filter in die Security-Chain einbinden**: Den `InviteTokenAuthenticationFilter` nach dem `SessionManagementFilter` registrieren, sodass er nach der Session-Verwaltung aber vor der Autorisierungsprüfung ausgeführt wird.

4. **Autorisierungsregeln anpassen**: Die Regel für `/api/schaetzdurchfuehrungen/**` erweitern, sodass sowohl `authenticated()` (bestehende Sessions) als auch die neue `ROLE_INVITE_SCHAETZER`-Authority akzeptiert werden. Da `authenticated()` bereits alle authentifizierten Benutzer akzeptiert und der Filter eine Authentication setzt, ist keine Regeländerung nötig — die bestehende `.authenticated()`-Regel greift automatisch.

**File**: `frontend/src/app/core/interceptors/auth.interceptor.ts`

**Spezifische Änderungen**:
5. **Invite-Kontext im Interceptor berücksichtigen**: Den Auth-Interceptor anpassen, sodass bei 401-Responses auf Requests, die aus dem Invite-Kontext stammen (URL enthält `/api/schaetzdurchfuehrungen/` und aktuelle Route ist `/invite/`), NICHT auf `/login` umgeleitet wird, sondern ein Fehler im UI angezeigt wird. Dies ist eine Absicherung für den Fall, dass die Session abläuft.

## Testing Strategy

### Validation Approach

Die Teststrategie folgt einem zweiphasigen Ansatz: Zuerst werden Counterexamples aufgedeckt, die den Bug auf dem unfixierten Code demonstrieren, dann wird verifiziert, dass der Fix korrekt funktioniert und bestehendes Verhalten bewahrt.

### Exploratory Bug Condition Checking

**Goal**: Counterexamples aufdecken, die den Bug VOR der Implementierung des Fixes demonstrieren. Root-Cause-Analyse bestätigen oder widerlegen.

**Test Plan**: MockMvc-Tests schreiben, die den Invite-Flow simulieren: Zuerst `GET /api/invite/{token}` aufrufen, dann mit derselben Session eine Schreiboperation ausführen. Diese Tests auf dem UNFIXIERTEN Code ausführen, um die 401-Fehler zu beobachten.

**Test Cases**:
1. **Invite-Flow Schaetzwert Test**: `GET /api/invite/{token}` → `PUT .../schaetzwerte` mit derselben Session (wird auf unfixiertem Code mit 401 fehlschlagen)
2. **Invite-Flow Abschliessen Test**: `GET /api/invite/{token}` → `POST .../abschliessen` mit derselben Session (wird auf unfixiertem Code mit 401 fehlschlagen)
3. **Invite-Flow Wiedereroeffnen Test**: `GET /api/invite/{token}` → `POST .../wiedereroeffnen` mit derselben Session (wird auf unfixiertem Code mit 401 fehlschlagen)
4. **Abgelaufener Token Test**: `GET /api/invite/{expired-token}` → Schreiboperation (soll auch nach Fix fehlschlagen)

**Expected Counterexamples**:
- Schreiboperationen nach Invite-Link-Zugang liefern 401 statt 200
- Ursache: Keine Authentication im SecurityContext nach `permitAll()`-Endpunkt

### Fix Checking

**Goal**: Verifizieren, dass für alle Inputs, bei denen die Bug-Condition gilt, die gefixte Funktion das erwartete Verhalten produziert.

**Pseudocode:**
```
FOR ALL request WHERE isBugCondition(request) DO
  session := performInviteAccess(request.token)
  result := performWriteOperation(session, request.writeEndpoint)
  ASSERT result.status == 200
  ASSERT result.body IS valid response
END FOR
```

### Preservation Checking

**Goal**: Verifizieren, dass für alle Inputs, bei denen die Bug-Condition NICHT gilt, die gefixte Funktion dasselbe Ergebnis wie die ursprüngliche Funktion produziert.

**Pseudocode:**
```
FOR ALL request WHERE NOT isBugCondition(request) DO
  ASSERT securityBehavior_original(request) = securityBehavior_fixed(request)
END FOR
```

**Testing Approach**: Property-Based Testing wird für Preservation Checking empfohlen, weil:
- Es automatisch viele Testfälle über den gesamten Input-Raum generiert
- Es Randfälle abdeckt, die manuelle Unit-Tests übersehen könnten
- Es starke Garantien bietet, dass das Verhalten für alle Nicht-Bug-Inputs unverändert bleibt

**Test Plan**: Verhalten auf UNFIXIERTEM Code für reguläre authentifizierte Zugriffe und unautorisierte Zugriffe beobachten, dann Property-Based Tests schreiben, die dieses Verhalten nach dem Fix verifizieren.

**Test Cases**:
1. **Projektmanager-Session Preservation**: Verifizieren, dass authentifizierte Projektmanager weiterhin alle Schätzdurchführungs-Endpunkte nutzen können
2. **Unautorisierter Zugriff Preservation**: Verifizieren, dass Requests ohne Session und ohne Invite-Token weiterhin 401 erhalten
3. **Rollenbasierte Zugriffskontrolle Preservation**: Verifizieren, dass `/api/projekte/**` und `/api/schaetzanforderungen/**` weiterhin PROJEKTMANAGER-Rolle erfordern
4. **Invite-Token-Validierung Preservation**: Verifizieren, dass ungültige (400) und abgelaufene (410) Tokens weiterhin korrekt behandelt werden

### Unit Tests

- SecurityConfig-Tests: Invite-Flow mit Session-Etablierung für alle drei Schreibendpunkte
- InviteTokenAuthenticationFilter-Tests: Token-Extraktion, Validierung, Authentication-Erstellung
- Auth-Interceptor-Tests: Kein Redirect auf `/login` im Invite-Kontext bei 401
- Controller-Tests: Bestehende Tests erweitern um Invite-Session-Szenarien

### Property-Based Tests

- Generiere zufällige HTTP-Requests (verschiedene Pfade, Methoden, Auth-Zustände) und verifiziere, dass die Autorisierungsentscheidung für Nicht-Invite-Requests identisch bleibt (jqwik + Spring Boot Test)
- Generiere zufällige gültige Invite-Tokens und verifiziere, dass nach Session-Etablierung alle Schreiboperationen erfolgreich sind
- Generiere zufällige Kombinationen aus Token-Zustand (gültig, ungültig, abgelaufen) und Endpunkt und verifiziere korrektes Verhalten

### Integration Tests

- End-to-End Invite-Flow: Token-Zugang → Schätzwert eintragen → Abschließen → Wiedereröffnen in einer Session
- Session-Persistenz: Verifizieren, dass die Invite-Session über mehrere Requests hinweg bestehen bleibt
- Parallele Sessions: Verifizieren, dass Invite-Sessions und reguläre Projektmanager-Sessions sich nicht gegenseitig beeinflussen
