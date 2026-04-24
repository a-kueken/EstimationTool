package de.twinbait.schaetztool.schaetzanforderung.application.port.out;

public interface ExcelExportPort {
    byte[] exportieren(SchaetzanforderungExportDaten daten);
}
