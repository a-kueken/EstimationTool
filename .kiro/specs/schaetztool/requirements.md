# Anforderungsdokument

## Einführung

Eine Webanwendung zur Verwaltung und Durchführung von Aufwandsschätzungen für IT-Projekte. Das System ermöglicht es Projektmanagern, strukturierte High-Level-Schätzprozesse in der Projektsetup-Phase durchzuführen, um Budgetbedarfe zu ermitteln. Mehrere Schätzer können unabhängig voneinander Schätzungen in Personentagen abgeben, die anschließend vom Projektmanager konsolidiert werden.

## MVP-Abgrenzung

**MVP (Minimum Viable Product):** Anforderungen 1-10, 12-13
**Zukünftige Erweiterung:** Anforderungen 11 (Registrierte Benutzer), 14 (Kopieren von Schätzanforderungen), 15 (Jira-Integration)

## Glossar

- **Schätztool**: Die Webanwendung zur Verwaltung von IT-Projekt-Aufwandsschätzungen
- **Projekt**: Eine IT-Initiative mit Name, Beschreibung und zugeordnetem Kunden
- **Schätzanforderung**: Eine Sammlung von zu schätzenden Anforderungen innerhalb eines Projekts mit eigenem Lebenszyklus
- **Anforderungsgruppe**: Eine logische Gruppierung von Anforderungen mit Bezeichnung und optionaler Beschreibung
- **Anforderung**: Eine einzelne zu schätzende Arbeitseinheit mit Bezeichnung und optionaler Beschreibung
- **Projektmanager**: Ein Benutzer mit Berechtigung zur Verwaltung von Projekten und Schätzanforderungen, kann gleichzeitig auch als Schätzer fungieren
- **Schätzer**: Ein Benutzer, der Aufwandsschätzungen in Personentagen durchführt, kann über Invite-Link oder als registrierter Benutzer teilnehmen
- **Schätzdurchführung**: Eine individuelle Kopie einer Schätzanforderung für einen spezifischen Schätzer
- **Invite-Link**: Ein eindeutiger, zeitlich begrenzter Link, der Schätzern direkten Zugang zu einer spezifischen Schätzdurchführung ermöglicht
- **Jira-ID**: Eine eindeutige Kennung, die eine Anforderung mit dem entsprechenden Jira-Ticket verknüpft
- **Personentage**: Die Maßeinheit für Aufwandsschätzungen (PT)

## Anforderungen

### Anforderung 1 [MVP]

**User Story:** Als Projektmanager möchte ich IT-Projekte erstellen und verwalten, damit ich strukturierte Aufwandsschätzungen für verschiedene Kunden durchführen kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager ein neues Projekt erstellt, DANN SOLL das Schätztool das Projekt mit Name, Beschreibung und Kunde speichern
2. WENN ein Projektmanager Projektdetails bearbeitet, DANN SOLL das Schätztool die Änderungen validieren und persistent speichern
3. WENN ein Projektmanager ein Projekt löscht, DANN SOLL das Schätztool alle zugehörigen Schätzanforderungen entfernen
4. WENN ein Projektmanager die Projektliste aufruft, DANN SOLL das Schätztool nur die von ihm erstellten Projekte mit Grundinformationen anzeigen

### Anforderung 2 [MVP]

**User Story:** Als Projektmanager möchte ich Schätzanforderungen zu Projekten erstellen, damit ich mehrere Schätzzyklen im Projektlebenszyklus durchführen kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager eine neue Schätzanforderung erstellt, DANN SOLL das Schätztool diese mit Bezeichnung, Erstellungsdatum und Status "Neu" dem Projekt zuordnen
2. WENN ein Projektmanager Schätzanforderungen bearbeitet, DANN SOLL das Schätztool die Änderungen validieren und speichern
3. WENN ein Projektmanager Schätzanforderungen löscht, DANN SOLL das Schätztool alle zugehörigen Anforderungen und Schätzdurchführungen entfernen
4. WENN ein Projektmanager die Schätzanforderungen eines Projekts aufruft, DANN SOLL das Schätztool nur die von ihm erstellten Schätzanforderungen mit Status und Grundinformationen anzeigen

### Anforderung 3 [MVP]

**User Story:** Als Projektmanager möchte ich Anforderungen und Anforderungsgruppen strukturieren, damit ich granulare Schätzungen für einzelne Arbeitseinheiten organisieren kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager eine neue Anforderungsgruppe erstellt, DANN SOLL das Schätztool die Gruppe mit Bezeichnung und optionaler Beschreibung der Schätzanforderung zuordnen
2. WENN ein Projektmanager eine neue Anforderung erstellt, DANN SOLL das Schätztool die Anforderung mit Bezeichnung und optionaler Beschreibung einer Anforderungsgruppe zuordnen
3. WENN ein Projektmanager Anforderungsgruppen oder Anforderungen bearbeitet, DANN SOLL das Schätztool die Änderungen validieren und speichern
4. WENN ein Projektmanager Anforderungsgruppen oder Anforderungen löscht, DANN SOLL das Schätztool alle zugehörigen Schätzungen entfernen

### Anforderung 4 [MVP]

**User Story:** Als Projektmanager möchte ich Schätzprozesse starten und Schätzer zuweisen, damit ich kollaborative Aufwandsschätzungen durchführen kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager Schätzer zu einer Schätzanforderung hinzufügt, DANN SOLL das Schätztool die E-Mail-Adressen der Schätzanforderung zuordnen
2. WENN ein Projektmanager eine Schätzung startet, DANN SOLL das Schätztool den Status der Schätzanforderung auf "In Schätzung" setzen
3. WENN eine Schätzanforderung in den Status "In Schätzung" wechselt, DANN SOLL das Schätztool für jede E-Mail-Adresse eine Schätzdurchführung mit eindeutigem Invite-Link erstellen
4. WENN Schätzdurchführungen erstellt werden, DANN SOLL das Schätztool Invite-Links per E-Mail an die entsprechenden Schätzer versenden
5. WENN ein Projektmanager den Status der Schätzer einsehen möchte, DANN SOLL das Schätztool eine Übersicht aller Schätzer-E-Mail-Adressen mit ihrem aktuellen Bearbeitungsstatus anzeigen

### Anforderung 5 [MVP]

**User Story:** Als Schätzer möchte ich meine Schätzdurchführung bearbeiten und Aufwände in Personentagen schätzen, damit ich zum kollektiven Schätzprozess beitragen kann.

#### Akzeptanzkriterien

1. WENN ein Schätzer seine Schätzdurchführung öffnet, DANN SOLL das Schätztool alle Anforderungsgruppen und Anforderungen zur Bearbeitung anzeigen
2. WENN ein Schätzer Personentage für eine Anforderung einträgt, DANN SOLL das Schätztool den Wert speichern ohne die Schätzdurchführung abzuschließen
3. WENN ein Schätzer einen optionalen Kommentar zu einer Anforderung hinzufügt, DANN SOLL das Schätztool den Kommentar mit der Schätzung speichern
4. WENN ein Schätzer Gruppensummen und Gesamtsumme einsehen möchte, DANN SOLL das Schätztool die berechneten Summen seiner eingegebenen Werte anzeigen
5. WENN ein Schätzer die Schätzungen anderer Schätzer einsehen möchte, DANN SOLL das Schätztool den Zugriff verweigern

### Anforderung 6 [MVP]

**User Story:** Als Schätzer möchte ich meine Schätzdurchführung abschließen, damit der Projektmanager meine Schätzungen zur Konsolidierung verwenden kann.

#### Akzeptanzkriterien

1. WENN ein Schätzer seine Schätzdurchführung abschließt und nicht alle Anforderungen geschätzt wurden, DANN SOLL das Schätztool eine Warnung über unvollständige Schätzungen anzeigen
2. WENN ein Schätzer seine Schätzdurchführung trotz Warnung abschließt, DANN SOLL das Schätztool den Abschluss akzeptieren und den Status auf "Abgeschlossen" setzen
3. WENN ein Schätzer seine abgeschlossene Schätzdurchführung einsehen möchte, DANN SOLL das Schätztool die Schätzung zur Ansicht bereitstellen
4. WENN ein Schätzer seine abgeschlossene Schätzdurchführung erneut bearbeiten möchte, DANN SOLL das Schätztool den Status auf "In Bearbeitung" zurücksetzen und die Bearbeitung ermöglichen
5. WENN ein Projektmanager eine Schätzanforderung forciert abschließt, DANN SOLL das Schätztool alle zugehörigen Schätzdurchführungen automatisch abschließen

### Anforderung 7 [MVP]

**User Story:** Als Projektmanager möchte ich den Übergang zur Konsolidierung steuern, damit ich Schätzprozesse auch bei verzögerten Schätzern abschließen kann.

#### Akzeptanzkriterien

1. WENN alle Schätzer ihre Schätzdurchführungen abgeschlossen haben, DANN SOLL das Schätztool den Status der Schätzanforderung automatisch auf "Geschätzt" setzen
2. WENN ein Projektmanager eine Schätzanforderung manuell auf "Geschätzt" setzt, DANN SOLL das Schätztool alle offenen Schätzdurchführungen automatisch abschließen
3. WENN eine Schätzanforderung im Status "Geschätzt" ist, DANN SOLL das Schätztool dem Projektmanager alle abgeschlossenen Schätzungen zur Einsicht bereitstellen
4. WÄHREND eine Schätzanforderung im Status "In Schätzung" ist, DANN SOLL das Schätztool dem Projektmanager den Zugriff auf konkrete Schätzwerte verweigern, jedoch den Fortschritt pro Schätzer anzeigen (Anzahl geschätzter Anforderungen von Gesamtanzahl)

### Anforderung 8 [MVP]

**User Story:** Als Projektmanager möchte ich Schätzungen konsolidieren und finalisieren, damit ich verlässliche Aufwandsdaten für die Projektplanung erhalte.

#### Akzeptanzkriterien

1. WENN ein Projektmanager die Finalisierung einer Schätzanforderung startet, DANN SOLL das Schätztool alle Schätzerwerte, Kommentare sowie Mittelwert, Minimum und Maximum pro Anforderung anzeigen
2. WENN ein Projektmanager finale Schätzwerte pro Anforderung einträgt, DANN SOLL das Schätztool die finalen Werte speichern
3. WENN ein Projektmanager die Schätzanforderung abschließt, DANN SOLL das Schätztool den Status auf "Abgeschlossen" setzen
4. WENN eine Schätzanforderung abgeschlossen ist, DANN SOLL das Schätztool weitere Bearbeitungen verhindern
5. WENN finale Schätzwerte angezeigt werden, DANN SOLL das Schätztool Gruppensummen und Gesamtsumme berechnen und anzeigen

### Anforderung 9 [MVP]

**User Story:** Als Schätzer möchte ich nach Abschluss des Schätzprozesses meine Schätzungen einsehen, damit ich die Ergebnisse nachvollziehen kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager eine Schätzanforderung final abschließt, DANN SOLL das Schätztool alle zugehörigen Schätzdurchführungen für Schätzer schreibgeschützt setzen
2. WENN ein Schätzer seine abgeschlossene Schätzdurchführung aufruft, DANN SOLL das Schätztool die Schätzung in einer Archivansicht ohne Bearbeitungsmöglichkeit anzeigen
3. WENN ein Schätzer Änderungen an einer archivierten Schätzdurchführung versucht, DANN SOLL das Schätztool die Änderung verweigern
4. WENN ein Schätzer seine Archivansicht aufruft, DANN SOLL das Schätztool alle seine Schätzwerte, Kommentare sowie berechnete Summen anzeigen

### Anforderung 10 [MVP]

**User Story:** Als Benutzer möchte ich mich sicher authentifizieren, damit nur berechtigte Personen auf Projekte und Schätzungen zugreifen können.

#### Akzeptanzkriterien

1. WENN ein Benutzer sich anmeldet, DANN SOLL das Schätztool die Anmeldedaten validieren und eine sichere Sitzung erstellen
2. WENN ein nicht authentifizierter Benutzer auf geschützte Bereiche zugreift, DANN SOLL das Schätztool den Zugriff verweigern und zur Anmeldung weiterleiten
3. WENN ein Schätzer auf Projektmanager-Funktionen zugreift, DANN SOLL das Schätztool den Zugriff basierend auf der Benutzerrolle verweigern
4. WENN ein Projektmanager auf Projekte oder Schätzanforderungen anderer Projektmanager zugreift, DANN SOLL das Schätztool den Zugriff verweigern
5. WENN ein Benutzer sich abmeldet, DANN SOLL das Schätztool die Sitzung beenden und alle gespeicherten Authentifizierungsdaten löschen

### Anforderung 11 [ZUKÜNFTIG]

**User Story:** Als registrierter Benutzer möchte ich meine zugewiesenen Schätzdurchführungen einsehen, damit ich alle Schätzaufgaben verwalten kann, unabhängig davon ob ich Projektmanager oder Schätzer bin.

#### Akzeptanzkriterien

1. WENN ein registrierter Benutzer seine Schätzdurchführungen aufruft, DANN SOLL das Schätztool alle ihm zugewiesenen Schätzdurchführungen mit Status und Projektinformationen anzeigen
2. WENN ein Benutzer sowohl Projektmanager als auch Schätzer ist, DANN SOLL das Schätztool beide Rollen und entsprechende Funktionen bereitstellen
3. WENN ein registrierter Benutzer eine Schätzdurchführung aus der Liste auswählt, DANN SOLL das Schätztool die entsprechende Schätzansicht öffnen
4. WENN ein registrierter Benutzer Schätzdurchführungen in verschiedenen Projekten hat, DANN SOLL das Schätztool diese nach Projekt oder Status filterbar anzeigen


### Anforderung 12 [MVP]

**User Story:** Als Schätzer möchte ich über einen Invite-Link direkt auf meine Schätzdurchführung zugreifen, damit ich ohne Registrierung am Schätzprozess teilnehmen kann.

#### Akzeptanzkriterien

1. WENN ein Schätzer einen Invite-Link aufruft, DANN SOLL das Schätztool die entsprechende Schätzdurchführung ohne weitere Authentifizierung bereitstellen
2. WENN ein Invite-Link ungültig oder abgelaufen ist, DANN SOLL das Schätztool eine entsprechende Fehlermeldung anzeigen
3. WENN ein Invite-Link älter als 7 Tage ist, DANN SOLL das Schätztool den Link als abgelaufen betrachten und den Zugriff verweigern
4. WENN ein Schätzer über einen Invite-Link zugreift, DANN SOLL das Schätztool alle Funktionen zur Schätzbearbeitung wie für registrierte Benutzer bereitstellen
5. WENN ein Schätzer seine Schätzdurchführung über Invite-Link abschließt, DANN SOLL das Schätztool den Status entsprechend aktualisieren
6. WENN ein Schätzer den Invite-Link später erneut aufruft, DANN SOLL das Schätztool die bereits eingegebenen Schätzwerte anzeigen
### Anforderung 13 [MVP]

**User Story:** Als Projektmanager möchte ich abgeschlossene Schätzanforderungen als Excel-Datei exportieren, damit ich die Ergebnisse für Budgetplanung und Kundenpräsentationen verwenden kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager eine abgeschlossene Schätzanforderung exportiert, DANN SOLL das Schätztool eine Excel-Datei mit allen finalen Schätzwerten generieren
2. WENN die Excel-Datei erstellt wird, DANN SOLL das Schätztool Projektinformationen, Anforderungsgruppen, Anforderungen und finale Personentage strukturiert darstellen
3. WENN die Excel-Datei erstellt wird, DANN SOLL das Schätztool Gruppensummen und Gesamtsumme in der Datei berechnen und anzeigen
4. WENN ein Projektmanager den Export startet, DANN SOLL das Schätztool die Datei zum Download bereitstellen
5. WENN die Excel-Datei generiert wird, DANN SOLL das Schätztool einen aussagekräftigen Dateinamen mit Projekt- und Schätzanforderungsbezeichnung verwenden
### Anforderung 14 [ZUKÜNFTIG]

**User Story:** Als Projektmanager möchte ich Anforderungsgruppen und Anforderungen aus bestehenden Schätzanforderungen kopieren, damit ich bei wiederholten Schätzungen im Projektverlauf Zeit spare.

#### Akzeptanzkriterien

1. WENN ein Projektmanager eine neue Schätzanforderung erstellt, DANN SOLL das Schätztool eine Option zum Kopieren aus bestehenden Schätzanforderungen anbieten
2. WENN ein Projektmanager eine Schätzanforderung als Vorlage auswählt, DANN SOLL das Schätztool alle Anforderungsgruppen und Anforderungen in die neue Schätzanforderung kopieren
3. WENN Anforderungen kopiert werden, DANN SOLL das Schätztool nur die Struktur und Beschreibungen übernehmen, nicht die Schätzwerte
4. WENN kopierte Anforderungen in der neuen Schätzanforderung vorliegen, DANN SOLL das Schätztool dem Projektmanager ermöglichen, diese zu bearbeiten oder zu löschen
5. WENN eine Schätzanforderung als Vorlage verwendet wird, DANN SOLL das Schätztool die ursprüngliche Schätzanforderung unverändert lassen
### Anforderung 15 [ZUKÜNFTIG]

**User Story:** Als Projektmanager möchte ich Anforderungen aus einem Jira-Projekt importieren, damit ich bestehende Projektstrukturen für Schätzungen nutzen kann.

#### Akzeptanzkriterien

1. WENN ein Projektmanager einen Jira-Import startet, DANN SOLL das Schätztool eine Verbindung zu Jira herstellen und verfügbare Projekte anzeigen
2. WENN ein Projektmanager ein Jira-Projekt auswählt, DANN SOLL das Schätztool alle Epics als Anforderungsgruppen und zugeordnete Stories als Anforderungen importieren
3. WENN Jira-Daten importiert werden, DANN SOLL das Schätztool Epic-Namen als Gruppennamen und Story-Titel als Anforderungsnamen übernehmen
4. WENN Stories ohne zugeordnetes Epic existieren, DANN SOLL das Schätztool diese in einer Standard-Anforderungsgruppe "Sonstige" zusammenfassen
5. WENN der Import abgeschlossen ist, DANN SOLL das Schätztool dem Projektmanager ermöglichen, die importierten Anforderungen zu bearbeiten oder zu löschen
6. WENN Jira-Beschreibungen vorhanden sind, DANN SOLL das Schätztool diese als optionale Beschreibungen für Gruppen und Anforderungen übernehmen
7. WENN Anforderungen aus Jira importiert werden, DANN SOLL das Schätztool die Jira-Story-IDs persistent mit den Anforderungen verknüpfen
8. WENN eine Schätzanforderung abgeschlossen ist und Jira-verknüpfte Anforderungen enthält, DANN SOLL das Schätztool eine Option zum Rückschreiben der finalen Schätzwerte in die entsprechenden Jira-Tickets anbieten
9. WENN beim Rückschreiben Anforderungen ohne Jira-ID existieren, DANN SOLL das Schätztool diese als neue Stories in Jira anlegen und die generierten IDs zurückspeichern