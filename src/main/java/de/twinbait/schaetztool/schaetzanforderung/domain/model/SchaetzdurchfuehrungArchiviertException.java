package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class SchaetzdurchfuehrungArchiviertException extends SchaetztoolDomainException {

    public SchaetzdurchfuehrungArchiviertException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "SCHAETZDURCHFUEHRUNG_ARCHIVIERT";
    }
}
