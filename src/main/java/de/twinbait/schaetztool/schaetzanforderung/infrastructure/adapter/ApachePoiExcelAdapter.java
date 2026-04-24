package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.ExcelExportPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.AnforderungExportDaten;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungExportDaten.GruppenExportDaten;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Adapter für den Excel-Export mittels Apache POI.
 * Implementiert den ExcelExportPort aus der Application-Schicht.
 */
@Component
public class ApachePoiExcelAdapter implements ExcelExportPort {

    @Override
    public byte[] exportieren(SchaetzanforderungExportDaten daten) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Schätzung");

            CellStyle headerStyle = erstelleHeaderStyle(workbook);
            CellStyle gruppenStyle = erstelleGruppenStyle(workbook);
            CellStyle summenStyle = erstelleSummenStyle(workbook);

            int zeilenIndex = 0;

            // Projektname
            Row projektZeile = sheet.createRow(zeilenIndex++);
            Cell projektLabelCell = projektZeile.createCell(0);
            projektLabelCell.setCellValue("Projekt");
            projektLabelCell.setCellStyle(headerStyle);
            projektZeile.createCell(1).setCellValue(daten.projektName());

            // Schätzanforderungsbezeichnung
            Row saZeile = sheet.createRow(zeilenIndex++);
            Cell saLabelCell = saZeile.createCell(0);
            saLabelCell.setCellValue("Schätzanforderung");
            saLabelCell.setCellStyle(headerStyle);
            saZeile.createCell(1).setCellValue(daten.schaetzanforderungBezeichnung());

            // Leerzeile
            zeilenIndex++;

            // Spaltenüberschriften
            Row spaltenHeader = sheet.createRow(zeilenIndex++);
            Cell bezeichnungHeader = spaltenHeader.createCell(0);
            bezeichnungHeader.setCellValue("Bezeichnung");
            bezeichnungHeader.setCellStyle(headerStyle);
            Cell ptHeader = spaltenHeader.createCell(1);
            ptHeader.setCellValue("Personentage (PT)");
            ptHeader.setCellStyle(headerStyle);

            // Gruppen mit Anforderungen
            for (GruppenExportDaten gruppe : daten.gruppen()) {
                // Gruppenheader
                Row gruppenZeile = sheet.createRow(zeilenIndex++);
                Cell gruppenCell = gruppenZeile.createCell(0);
                gruppenCell.setCellValue(gruppe.bezeichnung());
                gruppenCell.setCellStyle(gruppenStyle);

                // Anforderungen
                for (AnforderungExportDaten anforderung : gruppe.anforderungen()) {
                    Row anforderungZeile = sheet.createRow(zeilenIndex++);
                    anforderungZeile.createCell(0).setCellValue(anforderung.bezeichnung());
                    Cell wertCell = anforderungZeile.createCell(1);
                    wertCell.setCellValue(anforderung.finalerWert().wert().doubleValue());
                }

                // Gruppensumme
                Row gruppensummeZeile = sheet.createRow(zeilenIndex++);
                Cell gruppensummeLabel = gruppensummeZeile.createCell(0);
                gruppensummeLabel.setCellValue("Gruppensumme");
                gruppensummeLabel.setCellStyle(summenStyle);
                Cell gruppensummeWert = gruppensummeZeile.createCell(1);
                gruppensummeWert.setCellValue(gruppe.gruppensumme().wert().doubleValue());
                gruppensummeWert.setCellStyle(summenStyle);
            }

            // Leerzeile vor Gesamtsumme
            zeilenIndex++;

            // Gesamtsumme
            Row gesamtsummeZeile = sheet.createRow(zeilenIndex);
            Cell gesamtsummeLabel = gesamtsummeZeile.createCell(0);
            gesamtsummeLabel.setCellValue("Gesamtsumme");
            gesamtsummeLabel.setCellStyle(summenStyle);
            Cell gesamtsummeWert = gesamtsummeZeile.createCell(1);
            gesamtsummeWert.setCellValue(daten.gesamtsumme().wert().doubleValue());
            gesamtsummeWert.setCellStyle(summenStyle);

            // Spaltenbreite anpassen
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("Fehler beim Erstellen der Excel-Datei", e);
        }
    }

    private CellStyle erstelleHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private CellStyle erstelleGruppenStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setItalic(true);
        style.setFont(font);
        return style;
    }

    private CellStyle erstelleSummenStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setBorderTop(BorderStyle.THIN);
        return style;
    }
}
