package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class UngueltigerStatusuebergangException extends SchaetztoolDomainException {

    public UngueltigerStatusuebergangException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "UNGUELTIGER_STATUSUEBERGANG";
    }
}
