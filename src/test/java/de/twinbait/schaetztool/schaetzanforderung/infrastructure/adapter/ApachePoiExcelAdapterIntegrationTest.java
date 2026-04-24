package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.AnforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.GruppenExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.Personentage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für ApachePoiExcelAdapter (ExcelExportPort).
 * Testet den Excel-Export mit konkreten Beispieldaten.
 * Validates: Requirements 13.1, 13.2, 13.3, 13.5
 */
@SpringBootTest
@ActiveProfiles("test")
@Epic("Infrastructure Adapter")
@Feature("E-Mail/Excel")
@Severity(SeverityLevel.CRITICAL)
class ApachePoiExcelAdapterIntegrationTest {

    @Autowired
    private ExcelExportPort excelExportPort;

    private SchaetzanforderungExportDaten testDaten;

    @BeforeEach
    void setUp() {
        List<AnforderungExportDaten> frontendAnforderungen = List.of(
                new AnforderungExportDaten("Login-Seite", new Personentage(new BigDecimal("5.0"))),
                new AnforderungExportDaten("Dashboard", new Personentage(new BigDecimal("8.0"))),
                new AnforderungExportDaten("Benutzerprofil", new Personentage(new BigDecimal("3.0")))
        );
        Personentage frontendSumme = new Personentage(new BigDecimal("16.0"));

        List<AnforderungExportDaten> backendAnforderungen = List.of(
                new AnforderungExportDaten("REST-API", new Personentage(new BigDecimal("10.0"))),
                new AnforderungExportDaten("Datenbankschema", new Personentage(new BigDecimal("4.0")))
        );
        Personentage backendSumme = new Personentage(new BigDecimal("14.0"));

        List<GruppenExportDaten> gruppen = List.of(
                new GruppenExportDaten("Frontend", frontendAnforderungen, frontendSumme),
                new GruppenExportDaten("Backend", backendAnforderungen, backendSumme)
        );

        Personentage gesamtsumme = new Personentage(new BigDecimal("30.0"));

        testDaten = new SchaetzanforderungExportDaten(
                "Webshop Relaunch",
                "Sprint 1 Schätzung",
                gruppen,
                gesamtsumme
        );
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
                    }
                }
            }
        }
        return zahlen;
    }

    // ── Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Export generiert eine gültige .xlsx-Datei")
    void exportieren_generiertGueltigeXlsxDatei() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        assertThat(excelBytes).isNotNull().isNotEmpty();
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            assertThat(workbook.getNumberOfSheets()).isGreaterThanOrEqualTo(1);
        }
    }

    @Test
    @DisplayName("Export enthält Projektinformationen")
    void exportieren_enthaeltProjektinformationen() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            List<String> texte = alleZellenTexte(sheet);

            assertThat(texte).anyMatch(t -> t.contains("Webshop Relaunch"));
            assertThat(texte).anyMatch(t -> t.contains("Sprint 1 Schätzung"));
        }
    }

    @Test
    @DisplayName("Export enthält alle Gruppen und Anforderungen")
    void exportieren_enthaeltGruppenUndAnforderungen() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            List<String> texte = alleZellenTexte(sheet);

            // Gruppen
            assertThat(texte).anyMatch(t -> t.contains("Frontend"));
            assertThat(texte).anyMatch(t -> t.contains("Backend"));

            // Anforderungen
            assertThat(texte).anyMatch(t -> t.contains("Login-Seite"));
            assertThat(texte).anyMatch(t -> t.contains("Dashboard"));
            assertThat(texte).anyMatch(t -> t.contains("Benutzerprofil"));
            assertThat(texte).anyMatch(t -> t.contains("REST-API"));
            assertThat(texte).anyMatch(t -> t.contains("Datenbankschema"));
        }
    }

    @Test
    @DisplayName("Export enthält korrekte Gruppensummen und Gesamtsumme")
    void exportieren_enthaeltKorrekteGruppensummenUndGesamtsumme() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            List<BigDecimal> zahlen = alleZellenZahlen(sheet);

            // Gruppensumme Frontend: 16.0
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("16.0")) == 0);
            // Gruppensumme Backend: 14.0
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("14.0")) == 0);
            // Gesamtsumme: 30.0
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("30.0")) == 0);
        }
    }

    @Test
    @DisplayName("Export enthält alle finalen Personentage-Werte")
    void exportieren_enthaeltAlleFinalePersonentageWerte() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);
            List<BigDecimal> zahlen = alleZellenZahlen(sheet);

            // Einzelne Werte: 5.0, 8.0, 3.0, 10.0, 4.0
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("5.0")) == 0);
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("8.0")) == 0);
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("3.0")) == 0);
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("10.0")) == 0);
            assertThat(zahlen).anyMatch(z -> z.compareTo(new BigDecimal("4.0")) == 0);
        }
    }

    @Test
    @DisplayName("Export hat eine sinnvolle Struktur mit Kopfzeilen und Datenzeilen")
    void exportieren_hatSinnvolleStruktur() throws Exception {
        // Act
        byte[] excelBytes = excelExportPort.exportieren(testDaten);

        // Assert
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(excelBytes))) {
            Sheet sheet = workbook.getSheetAt(0);

            // Mindestens so viele Zeilen wie: Header + 2 Gruppen + 5 Anforderungen + Summenzeilen
            assertThat(sheet.getPhysicalNumberOfRows()).isGreaterThanOrEqualTo(8);

            // Erste Zeile(n) sollten Projektinfo oder Header enthalten
            Row ersteZeile = sheet.getRow(0);
            assertThat(ersteZeile).isNotNull();
            assertThat(ersteZeile.getPhysicalNumberOfCells()).isGreaterThanOrEqualTo(1);
        }
    }
}
