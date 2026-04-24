package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class UngueltigeEingabeException extends SchaetztoolDomainException {

    public UngueltigeEingabeException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "UNGUELTIGE_EINGABE";
    }
}
