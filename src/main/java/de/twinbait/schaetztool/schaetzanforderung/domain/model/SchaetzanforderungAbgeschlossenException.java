package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class SchaetzanforderungAbgeschlossenException extends SchaetztoolDomainException {

    public SchaetzanforderungAbgeschlossenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "SCHAETZANFORDERUNG_ABGESCHLOSSEN";
    }
}
