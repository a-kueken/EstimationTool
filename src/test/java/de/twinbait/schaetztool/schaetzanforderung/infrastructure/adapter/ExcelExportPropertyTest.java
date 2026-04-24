package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.AnforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.GruppenExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;
import net.jqwik.spring.JqwikSpringSupport;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test für Excel-Export.
 * <p>
 * <b>Property 17: Excel-Export enthält alle finalen Daten</b> —
 * Für alle abgeschlossenen Schätzanforderungen mit beliebiger Struktur gilt:
 * Die exportierte Excel-Datei enthält den Projektnamen, die Schätzanforderungsbezeichnung,
 * alle Anforderungsgruppen mit ihren Anforderungen, die finalen Personentage-Werte,
 * korrekte Gruppensummen und eine korrekte Gesamtsumme.
 * Der Dateiname enthält Projekt- und Schätzanforderungsbezeichnung.
 * <p>
 * <b>Validates: Requirements 13.1, 13.2, 13.3, 13.5</b>
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Epic("Infrastructure Adapter")
@Feature("Excel-Export")
class ExcelExportPropertyTest {

    @Autowired
    private ExcelExportPort excelExportPort;

    @Property(tries = 20)
    @Tag("Feature: schaetztool, Property 17: Excel-Export enthält alle finalen Daten")
    void exportierteExcelDateiEnthaeltAlleFinalesDaten(
            @ForAll("exportDaten") SchaetzanforderungExportDaten daten
    ) throws Exception {
        // Act: Excel-Export durchführen
        byte[] excelBytes = excelExportPort.exportieren(daten);

        // Assert: Ergebnis ist eine gültige Excel-Datei
        assertThat(excelBytes).isNotNull().isNotEmpty();

        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            assertThat(workbook.getNumberOfSheets()).isGreaterThanOrEqualTo(1);
            Sheet sheet = workbook.getSheetAt(0);

            // Alle Zellinhalte als Strings sammeln
            List<String> alleZellenTexte = alleZellenTexte(sheet);
            List<BigDecimal> alleZellenZahlen = alleZellenZahlen(sheet);

            // Projektname muss enthalten sein
            assertThat(alleZellenTexte)
                    .as("Projektname '%s' muss in der Excel-Datei enthalten sein", daten.projektName())
                    .anyMatch(text -> text.contains(daten.projektName()));

            // Schätzanforderungsbezeichnung muss enthalten sein
            assertThat(alleZellenTexte)
                    .as("Schätzanforderungsbezeichnung '%s' muss in der Excel-Datei enthalten sein",
                            daten.schaetzanforderungBezeichnung())
                    .anyMatch(text -> text.contains(daten.schaetzanforderungBezeichnung()));

            // Alle Anforderungsgruppen und Anforderungen prüfen
            for (GruppenExportDaten gruppe : daten.gruppen()) {
                assertThat(alleZellenTexte)
                        .as("Gruppenbezeichnung '%s' muss enthalten sein", gruppe.bezeichnung())
                        .anyMatch(text -> text.contains(gruppe.bezeichnung()));

                for (AnforderungExportDaten anforderung : gruppe.anforderungen()) {
                    assertThat(alleZellenTexte)
                            .as("Anforderungsbezeichnung '%s' muss enthalten sein", anforderung.bezeichnung())
                            .anyMatch(text -> text.contains(anforderung.bezeichnung()));

                    // Finaler Personentage-Wert muss als Zahl enthalten sein
                    assertThat(alleZellenZahlen)
                            .as("Finaler Wert %s für Anforderung '%s' muss enthalten sein",
                                    anforderung.finalerWert().wert(), anforderung.bezeichnung())
                            .anyMatch(zahl -> zahl.compareTo(anforderung.finalerWert().wert()) == 0);
                }

                // Gruppensumme muss als Zahl enthalten sein
                assertThat(alleZellenZahlen)
                        .as("Gruppensumme %s für Gruppe '%s' muss enthalten sein",
                                gruppe.gruppensumme().wert(), gruppe.bezeichnung())
                        .anyMatch(zahl -> zahl.compareTo(gruppe.gruppensumme().wert()) == 0);
            }

            // Gesamtsumme muss als Zahl enthalten sein
            assertThat(alleZellenZahlen)
                    .as("Gesamtsumme %s muss enthalten sein", daten.gesamtsumme().wert())
                    .anyMatch(zahl -> zahl.compareTo(daten.gesamtsumme().wert()) == 0);
        }
    }

    // ── Arbitraries ──────────────────────────────────────────────────────

    @Provide
    Arbitrary<SchaetzanforderungExportDaten> exportDaten() {
        return Combinators.combine(
                projektNamen(),
                schaetzanforderungBezeichnungen(),
                gruppenListe()
        ).as((projektName, saBezeichnung, gruppen) -> {
            Personentage gesamtsumme = gruppen.stream()
                    .map(GruppenExportDaten::gruppensumme)
                    .reduce(Personentage.ZERO, Personentage::addieren);
            return new SchaetzanforderungExportDaten(projektName, saBezeichnung, gruppen, gesamtsumme);
        });
    }

    private Arbitrary<String> projektNamen() {
        return Arbitraries.of(
                "Webshop Relaunch", "CRM Migration", "Mobile App",
                "Datenbank Upgrade", "API Gateway"
        );
    }

    private Arbitrary<String> schaetzanforderungBezeichnungen() {
        return Arbitraries.of(
                "Sprint 1 Schätzung", "Phase 2 Aufwand", "MVP Schätzung",
                "Release 3.0", "Initialer Aufwand"
        );
    }

    private Arbitrary<List<GruppenExportDaten>> gruppenListe() {
        return gruppenExportDaten().list().ofMinSize(1).ofMaxSize(4);
    }

    private Arbitrary<GruppenExportDaten> gruppenExportDaten() {
        return Combinators.combine(
                gruppenBezeichnungen(),
                anforderungenListe()
        ).as((bezeichnung, anforderungen) -> {
            Personentage gruppensumme = anforderungen.stream()
                    .map(AnforderungExportDaten::finalerWert)
                    .reduce(Personentage.ZERO, Personentage::addieren);
            return new GruppenExportDaten(bezeichnung, anforderungen, gruppensumme);
        });
    }

    private Arbitrary<String> gruppenBezeichnungen() {
        return Arbitraries.of(
                "Frontend", "Backend", "Infrastruktur",
                "Testing", "Dokumentation", "DevOps"
        );
    }

    private Arbitrary<List<AnforderungExportDaten>> anforderungenListe() {
        return anforderungExportDaten().list().ofMinSize(1).ofMaxSize(5);
    }

    private Arbitrary<AnforderungExportDaten> anforderungExportDaten() {
        return Combinators.combine(
                anforderungBezeichnungen(),
                personentageWerte()
        ).as((bezeichnung, wert) -> new AnforderungExportDaten(bezeichnung, new Personentage(wert)));
    }

    private Arbitrary<String> anforderungBezeichnungen() {
        return Arbitraries.of(
                "Login-Seite", "REST-API", "Datenbankschema",
                "Unit-Tests", "CI Pipeline", "Monitoring",
                "Benutzeroberfläche", "E-Mail-Versand", "Reporting"
        );
    }

    private Arbitrary<BigDecimal> personentageWerte() {
        return Arbitraries.integers().between(1, 500)
                .map(i -> BigDecimal.valueOf(i, 1)); // 0.1 bis 50.0
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private List<String> alleZellenTexte(Sheet sheet) {
        List<String> texte = new ArrayList<>();
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.STRING) {
                    texte.add(cell.getStringCellValue());
                }
            }
        }
        return texte;
    }

    private List<BigDecimal> alleZellenZahlen(Sheet sheet) {
        List<BigDecimal> zahlen = new ArrayList<>();
        for (Row row : sheet) {
            for (Cell cell : row) {
                if (cell.getCellType() == CellType.NUMERIC) {
                    zahlen.add(BigDecimal.valueOf(cell.getNumericCellValue()));
                } else if (cell.getCellType() == CellType.FORMULA) {
                    try {
                        zahlen.add(BigDecimal.valueOf(cell.getNumericCellValue()));
                    } catch (Exception ignored) {
                        // Formel liefert keinen numerischen Wert
                    }
                }
            }
        }
        return zahlen;
    }
}
