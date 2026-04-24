# Anforderungsdokument – UI-Redesign

## Einleitung

Dieses Dokument beschreibt die Anforderungen für das Redesign der bestehenden Angular-Frontend-Oberfläche des Schätztools. Das Zieldesign basiert auf einem React-Klick-Dummy und umfasst ein Dark Theme, eine neue Typografie, wiederverwendbare UI-Komponenten sowie überarbeitete und neue Screens. Die Backend-Services und API-Anbindung bleiben unverändert. Es findet kein Framework-Wechsel statt – Angular wird beibehalten.

## Glossar

- **Schätztool**: Die Gesamtanwendung zur IT-Projekt-Aufwandsschätzung.
- **Klick_Dummy**: Der React-basierte Prototyp im `Claude Design/`-Ordner, der als visuelle Referenz für das Zieldesign dient.
- **Design_System**: Die Sammlung wiederverwendbarer Angular-Komponenten, Farb-Tokens, Typografie-Regeln und Spacing-Variablen, die das einheitliche Erscheinungsbild der Anwendung definieren.
- **Topbar**: Die obere Navigationsleiste mit Logo, Breadcrumbs und Benutzerinformationen.
- **Card**: Eine UI-Komponente mit abgerundetem Rahmen, Hintergrundfarbe und optionalem Hover-Effekt zur Darstellung von Inhalten.
- **Badge**: Eine kompakte Status-Anzeige mit Farbpunkt und Text, die den aktuellen Zustand eines Elements visualisiert.
- **Modal**: Ein überlagerndes Dialogfenster mit halbtransparentem Hintergrund zur Eingabe oder Bestätigung von Aktionen.
- **Estimator_View**: Der Screen, in dem ein Schätzer seine Personentage-Schätzungen pro Anforderung eingibt.
- **Consolidation_View**: Der Screen, in dem der Projektmanager die Schätzwerte aller Schätzer vergleicht und finale Werte festlegt.
- **Projektmanager**: Die Benutzerrolle, die Projekte und Schätzanforderungen verwaltet.
- **Schätzer**: Die Benutzerrolle, die Aufwandsschätzungen in Personentagen abgibt.
- **Personentage**: Die Maßeinheit für den geschätzten Aufwand (abgekürzt PT).
- **Breadcrumb**: Ein Navigationselement in der Topbar, das den aktuellen Pfad innerhalb der Anwendung anzeigt.
- **Dark_Theme**: Das Farbschema der Anwendung mit dunklen Hintergrundfarben und hellen Textfarben.
- **Farb_Token**: Eine benannte CSS-Custom-Property, die einen Farbwert des Design_Systems repräsentiert.

## Anforderungen

### Anforderung 1: Design-System-Grundlagen

**User Story:** Als Entwickler möchte ich ein konsistentes Design-System mit Farb-Tokens, Typografie und Spacing-Variablen, damit alle Komponenten ein einheitliches Erscheinungsbild haben.

#### Akzeptanzkriterien

1. THE Design_System SHALL define CSS-Custom-Properties for all color tokens: `--color-bg-primary` (#12161C), `--color-bg-secondary` (#192332), `--color-text-primary` (#FFFFFF), `--color-text-secondary` (#B0BEC5), `--color-text-tertiary` (#78909C), `--color-orange` (#FF682D), `--color-amber` (#FFA000), `--color-teal` (#1CB4C6), `--color-lime` (#B2D34A), `--color-purple` (#513D69), `--color-red` (#FF232F), `--color-border` (rgba(255,255,255,0.08)), `--color-border-hover` (rgba(255,255,255,0.14)).
2. THE Design_System SHALL configure the font family "DM Sans" as the primary UI font and "DM Mono" as the font for numeric values and data displays.
3. THE Design_System SHALL provide spacing variables and border-radius tokens that match the Klick_Dummy specifications (border-radius: 8px for inputs, 10px for cards, 12px for modals, 14px for the login card, 20px for badges).

### Anforderung 2: Wiederverwendbare UI-Komponenten

**User Story:** Als Entwickler möchte ich wiederverwendbare Angular-Komponenten für alle UI-Primitiven des Klick_Dummys, damit Screens konsistent und effizient gebaut werden können.

#### Akzeptanzkriterien

1. THE Design_System SHALL provide a Badge component that displays a status text with a colored dot, where the color is derived from the status value (Neu: #78909C, In Schätzung: #FFA000, Geschätzt: #1CB4C6, Abgeschlossen: #B2D34A, Offen: #78909C, In Bearbeitung: #FFA000).
2. THE Design_System SHALL provide a Button component with the variants primary, secondary, ghost, danger, teal, lime, and amber, each with distinct background, text color, and border styling as defined in the Klick_Dummy.
3. THE Design_System SHALL provide Input, Textarea, and NumericInput components that use the Dark_Theme styling with focus-state border highlighting in orange.
4. THE Design_System SHALL provide a Field component that wraps form inputs with an uppercase label, optional required indicator, and optional hint text.
5. THE Design_System SHALL provide a Modal component with a semi-transparent overlay, close button, title, and content area.
6. THE Design_System SHALL provide a Confirm dialog component that extends the Modal with a message, cancel button, and confirm button.
7. THE Design_System SHALL provide a Topbar component with the application logo, breadcrumb navigation, user name display, user avatar, and a logout button.
8. THE Design_System SHALL provide a Card component with the background color `--color-bg-secondary`, border `--color-border`, border-radius 10px, and an optional hover effect (border changes to `--color-border-hover`, translateY(-1px)) when the Card is clickable.
9. THE Design_System SHALL provide a Tabs component with an active tab indicator (orange bottom border) and inactive tab styling.
10. THE Design_System SHALL provide a ProgressBar component that displays a filled bar proportional to the value/total ratio with color coding (lime for 100%, amber for partial, tertiary for 0%).
11. THE Design_System SHALL provide a Banner component with the variants info, warn, success, and error, each with a distinct icon and color scheme.
12. THE Design_System SHALL provide an EmptyState component with an icon, title, subtitle, and optional action button.

### Anforderung 3: Login-Screen Redesign

**User Story:** Als Projektmanager möchte ich einen visuell ansprechenden Login-Screen mit Branding, damit die Anwendung professionell wirkt.

#### Akzeptanzkriterien

1. WHEN the Login-Screen is displayed, THE Schätztool SHALL render a centered login card with the application logo (orange square with "S"), the application name "Schätztool", and the subtitle "IT-Projekt-Aufwandsschätzungen" above the form.
2. THE Login-Screen SHALL display form fields for E-Mail-Adresse and Passwort using the Field and Input components of the Design_System.
3. THE Login-Screen SHALL display a "Passwort vergessen?" link styled in teal color below the password field.
4. THE Login-Screen SHALL display a full-width primary Button with the label "Anmelden" that changes to "Anmelden …" while the login request is in progress.
5. THE Login-Screen SHALL display a divider followed by a hint "Schätzer? Direkt per Invite-Link →" that navigates to the invite route.
6. THE Login-Screen SHALL display a footer text "© 2026 Schätztool · MVP v1.0" below the login card.
7. IF the login request returns an authentication error, THEN THE Login-Screen SHALL display an error message within the form card.

### Anforderung 4: Dashboard-Screen Redesign

**User Story:** Als Projektmanager möchte ich ein Dashboard mit Projekt-Cards in einem Grid-Layout, damit ich alle Projekte auf einen Blick sehe und schnell navigieren kann.

#### Akzeptanzkriterien

1. THE Dashboard-Screen SHALL display the Topbar with the breadcrumb "Projekte".
2. THE Dashboard-Screen SHALL display a page header with the title "Meine Projekte", a subtitle showing the count of projects and estimation requests, and a primary Button "+ Neues Projekt".
3. THE Dashboard-Screen SHALL display projects in a responsive grid layout (grid-template-columns: repeat(auto-fill, minmax(320px, 1fr))) using Card components.
4. WHEN a project Card is displayed, THE Dashboard-Screen SHALL show the project name, customer name in teal, creation date in DM Mono font, a truncated description (max 95 characters), the count of estimation requests, and status Badges for active statuses.
5. THE Dashboard-Screen SHALL display a dashed-border "Neues Projekt" tile at the end of the grid that opens the project creation Modal.
6. WHEN the user clicks "+ Neues Projekt", THE Dashboard-Screen SHALL open a Modal with fields for Projektname (required), Kunde (required), and Beschreibung (optional).
7. WHEN the user clicks a project Card, THE Dashboard-Screen SHALL navigate to the Project Detail screen for that project.

### Anforderung 5: Project-Detail-Screen Redesign

**User Story:** Als Projektmanager möchte ich eine Projektdetailseite mit einer Header-Card und einer Liste der Schätzanforderungen, damit ich den Projektstatus überblicken und Schätzanforderungen verwalten kann.

#### Akzeptanzkriterien

1. THE Project-Detail-Screen SHALL display the Topbar with breadcrumbs "Projekte > {Projektname}".
2. THE Project-Detail-Screen SHALL display a project header Card with the customer name (uppercase, teal), project name, description, creation date, and count of estimation requests.
3. THE Project-Detail-Screen SHALL display a list of estimation requests sorted by status priority (In Schätzung > Geschätzt > Neu > Abgeschlossen), each showing the name, creation date, status Badge, an "Öffnen" button, and a delete button.
4. WHEN no estimation requests exist, THE Project-Detail-Screen SHALL display an EmptyState component with the message "Keine Schätzanforderungen" and a creation button.
5. WHEN the user clicks "+ Neue Schätzanforderung", THE Project-Detail-Screen SHALL open a Modal with a field for the designation.
6. WHEN the user clicks the delete button on an estimation request, THE Project-Detail-Screen SHALL display a Confirm dialog before executing the deletion.

### Anforderung 6: Estimation-Detail-Screen Redesign

**User Story:** Als Projektmanager möchte ich eine Schätzanforderungs-Detailseite mit drei Tabs (Anforderungen, Schätzer, Status & Fortschritt), damit ich den gesamten Schätzprozess an einem Ort verwalten kann.

#### Akzeptanzkriterien

1. THE Estimation-Detail-Screen SHALL display the Topbar with breadcrumbs "Projekte > {Projektname} > {Schätzanforderungsname}".
2. THE Estimation-Detail-Screen SHALL display a header with the estimation request name, status Badge, creation date, and context-sensitive action buttons based on the current status.
3. THE Estimation-Detail-Screen SHALL display a Tabs component with the tabs "Anforderungen", "Schätzer", and "Status & Fortschritt" (the third tab is only visible when the status is not "Neu").
4. WHILE the status is "Neu", THE Estimation-Detail-Screen SHALL display a "Schätzung starten" button that is disabled until at least one group with one requirement and one estimator exist.
5. WHILE the status is "In Schätzung", THE Estimation-Detail-Screen SHALL display a "Schätzung beenden" button (amber variant) and a "Schätzer-Ansicht" button.
6. WHILE the status is "Geschätzt", THE Estimation-Detail-Screen SHALL display a "Konsolidierung starten" button (lime variant).
7. WHILE the status is "Abgeschlossen", THE Estimation-Detail-Screen SHALL display an "Excel-Export" button and an "Ergebnis anzeigen" button.
8. WHEN the "Anforderungen" tab is active, THE Estimation-Detail-Screen SHALL display requirement groups as collapsible Card sections with group name, description, requirement count, and nested requirements.
9. WHILE the status is "Neu", THE Estimation-Detail-Screen SHALL allow adding and deleting groups and requirements via Modals and delete buttons.
10. WHEN the "Schätzer" tab is active and the status is "Neu", THE Estimation-Detail-Screen SHALL display an info Banner, a list of estimator emails, and an input field to add new estimators.
11. WHEN the "Schätzer" tab is active and the status is not "Neu", THE Estimation-Detail-Screen SHALL display each estimator with an avatar circle, email, ProgressBar, and status Badge.
12. WHEN the "Status & Fortschritt" tab is active, THE Estimation-Detail-Screen SHALL display three summary cards (Abgeschlossen, In Bearbeitung, Offen) and a table with estimator details including email, status Badge, and ProgressBar.

### Anforderung 7: Estimator-View (neuer Screen)

**User Story:** Als Schätzer möchte ich eine dedizierte Ansicht, in der ich meine Personentage-Schätzungen pro Anforderung eingeben kann, damit ich den Schätzprozess effizient durchführen kann.

#### Akzeptanzkriterien

1. THE Estimator_View SHALL display a minimal header with the application logo, the estimator email, and a back navigation button.
2. THE Estimator_View SHALL display a header section with the label "Schätzdurchführung", the estimation request name, a ProgressBar showing the completion status, and a text "{n} von {total} geschätzt".
3. THE Estimator_View SHALL display an info Banner with the instruction to estimate effort in Personentagen.
4. THE Estimator_View SHALL display requirement groups, each with the group name, description, and a group total in PT.
5. WHEN a requirement is displayed within a group, THE Estimator_View SHALL show the requirement name, description, a NumericInput for the PT value, and a Textarea for an optional comment.
6. THE Estimator_View SHALL display a sticky bottom bar with the total effort ("Gesamtaufwand: {n} PT"), a "Zwischenspeichern" button (ghost variant), and a "Schätzung abschließen ✓" button (lime variant).
7. IF the estimator clicks "Schätzung abschließen" and not all requirements have been estimated, THEN THE Estimator_View SHALL display a Modal warning about incomplete estimation with the option to proceed or go back.
8. WHEN the estimation is successfully submitted, THE Estimator_View SHALL display a success screen with a checkmark, the message "Schätzdurchführung abgeschlossen", and a button to view the submitted estimation.

### Anforderung 8: Consolidation-View (neuer Screen)

**User Story:** Als Projektmanager möchte ich eine Konsolidierungsansicht mit einer Vergleichstabelle aller Schätzwerte, damit ich die Schätzungen vergleichen und finale Werte festlegen kann.

#### Akzeptanzkriterien

1. THE Consolidation_View SHALL display the Topbar with breadcrumbs "Projekte > {Projektname} > {Schätzanforderungsname} > Konsolidierung".
2. THE Consolidation_View SHALL display a header with the title "Konsolidierung", the estimation request name, the estimator count, an "Excel-Export" button, and a "Schätzanforderung abschließen" button (lime variant).
3. THE Consolidation_View SHALL display one table per requirement group with columns for the requirement name, one column per estimator (showing their PT value), Min, Ø (average), Max, and Final (PT).
4. WHEN a requirement row is displayed, THE Consolidation_View SHALL show the requirement name, description, estimator comments in italic purple text, individual PT values in DM Mono font, and the calculated Min/Ø/Max values in teal.
5. WHILE the estimation request is not closed, THE Consolidation_View SHALL display a NumericInput in the "Final (PT)" column for each requirement.
6. WHILE the estimation request is closed, THE Consolidation_View SHALL display the final PT values as read-only text in lime color.
7. THE Consolidation_View SHALL display a group subtotal row at the bottom of each group table and a total row showing the overall final effort.
8. WHEN the user clicks "Schätzanforderung abschließen", THE Consolidation_View SHALL display a Confirm dialog with the message that no further changes are possible after closing.
9. WHEN the estimation request is closed, THE Consolidation_View SHALL display a success Banner with the message "Schätzanforderung abgeschlossen. Keine weiteren Änderungen möglich."

### Anforderung 9: Routing und Navigation

**User Story:** Als Benutzer möchte ich über die Topbar-Breadcrumbs und definierte Routen zwischen allen Screens navigieren können, damit ich mich intuitiv durch die Anwendung bewegen kann.

#### Akzeptanzkriterien

1. THE Schätztool SHALL provide routes for the Estimator_View and the Consolidation_View in addition to the existing routes.
2. WHEN a Breadcrumb element in the Topbar is clickable, THE Schätztool SHALL navigate to the corresponding screen.
3. WHEN the user clicks the application logo in the Topbar, THE Schätztool SHALL navigate to the Dashboard-Screen.
4. WHEN the user clicks "Abmelden" in the Topbar, THE Schätztool SHALL log the user out and navigate to the Login-Screen.

### Anforderung 10: Bestehende Invite-Komponente Redesign

**User Story:** Als Schätzer möchte ich, dass die bestehende Invite-Komponente das neue Design_System verwendet, damit das Erscheinungsbild konsistent mit dem Rest der Anwendung ist.

#### Akzeptanzkriterien

1. THE Invite-Komponente SHALL use the Topbar component with a minimal configuration (logo and estimator email only, without breadcrumbs).
2. THE Invite-Komponente SHALL use the Card, Field, NumericInput, Textarea, Badge, ProgressBar, and Banner components from the Design_System.
3. THE Invite-Komponente SHALL display the group structure with group headers showing group name, description, and group total in PT, matching the layout of the Estimator_View.
4. THE Invite-Komponente SHALL display the sticky bottom bar with total effort and action buttons matching the Estimator_View layout.

### Anforderung 11: Responsive Verhalten und Barrierefreiheit

**User Story:** Als Benutzer möchte ich die Anwendung auf verschiedenen Bildschirmgrößen nutzen können und erwarte eine barrierefreie Bedienung, damit die Anwendung für alle zugänglich ist.

#### Akzeptanzkriterien

1. THE Schätztool SHALL render all screens correctly on viewport widths from 360px to 1920px.
2. THE Schätztool SHALL provide appropriate ARIA attributes (role, aria-label, aria-modal, aria-live) on all interactive elements, dialogs, and status messages.
3. THE Schätztool SHALL support keyboard navigation for all interactive elements including Cards, Buttons, Tabs, Modal close, and form inputs.
4. THE Schätztool SHALL maintain a minimum color contrast ratio of 4.5:1 for normal text and 3:1 for large text against the Dark_Theme background colors.
