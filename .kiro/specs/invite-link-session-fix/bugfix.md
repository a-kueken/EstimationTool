# Bugfix Requirements Document

## Introduction

Wenn ein Schätzer eine Schätzdurchführung über einen Invite-Link öffnet, wird die Schätzmaske korrekt angezeigt. Sobald jedoch ein Schätzwert eingegeben wird (oder eine andere schreibende Aktion ausgeführt wird), springt die Anwendung auf die Login-Maske. Die Ursache liegt darin, dass der öffentliche Invite-Endpunkt (`GET /api/invite/{token}`) keine Session etabliert, die nachfolgenden schreibenden Endpunkte (`PUT /api/schaetzdurchfuehrungen/{id}/schaetzwerte`, `POST .../abschliessen`, `POST .../wiedereroeffnen`) jedoch `authenticated()` in der SecurityConfig erfordern. Ohne gültige Session liefert das Backend 401, und der Frontend-Auth-Interceptor leitet auf `/login` um.

## Bug Analysis

### Current Behavior (Defect)

1.1 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und anschließend einen Schätzwert eingibt THEN liefert der PUT-Endpunkt `/api/schaetzdurchfuehrungen/{id}/schaetzwerte` einen HTTP 401 und die Anwendung leitet auf die Login-Maske um

1.2 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und die Schätzung abschließen möchte THEN liefert der POST-Endpunkt `/api/schaetzdurchfuehrungen/{id}/abschliessen` einen HTTP 401 und die Anwendung leitet auf die Login-Maske um

1.3 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und eine abgeschlossene Schätzung wiedereröffnen möchte THEN liefert der POST-Endpunkt `/api/schaetzdurchfuehrungen/{id}/wiedereroeffnen` einen HTTP 401 und die Anwendung leitet auf die Login-Maske um

### Expected Behavior (Correct)

2.1 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und einen Schätzwert eingibt THEN SHALL das System den Schätzwert erfolgreich speichern, ohne auf die Login-Maske umzuleiten

2.2 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und die Schätzung abschließen möchte THEN SHALL das System die Schätzung erfolgreich abschließen, ohne auf die Login-Maske umzuleiten

2.3 WHEN ein Schätzer eine Schätzdurchführung per Invite-Link öffnet und eine abgeschlossene Schätzung wiedereröffnen möchte THEN SHALL das System die Schätzung erfolgreich wiedereröffnen, ohne auf die Login-Maske umzuleiten

### Unchanged Behavior (Regression Prevention)

3.1 WHEN ein authentifizierter Benutzer (Projektmanager) Schätzdurchführungs-Endpunkte über eine reguläre Session aufruft THEN SHALL das System CONTINUE TO diese Anfragen wie bisher verarbeiten

3.2 WHEN ein nicht-authentifizierter Benutzer ohne gültigen Invite-Token auf geschützte `/api/schaetzdurchfuehrungen/**`-Endpunkte zugreift THEN SHALL das System CONTINUE TO mit HTTP 401 antworten

3.3 WHEN ein Benutzer den öffentlichen Invite-Endpunkt `GET /api/invite/{token}` mit einem gültigen Token aufruft THEN SHALL das System CONTINUE TO die Schätzdurchführungsdetails zurückgeben

3.4 WHEN ein Benutzer den Invite-Endpunkt mit einem abgelaufenen oder ungültigen Token aufruft THEN SHALL das System CONTINUE TO mit dem entsprechenden Fehlercode (410 bzw. 400) antworten

3.5 WHEN ein nicht-authentifizierter Benutzer auf Projekt- oder Schätzanforderungs-Endpunkte (`/api/projekte/**`, `/api/schaetzanforderungen/**`) zugreift THEN SHALL das System CONTINUE TO mit HTTP 401 antworten

3.6 WHEN der Frontend-Auth-Interceptor einen HTTP 401 von einem Nicht-Invite-Kontext empfängt THEN SHALL das System CONTINUE TO auf die Login-Maske umzuleiten
