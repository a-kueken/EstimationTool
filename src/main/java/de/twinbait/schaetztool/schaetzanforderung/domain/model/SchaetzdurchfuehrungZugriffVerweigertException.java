package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class SchaetzdurchfuehrungZugriffVerweigertException extends SchaetztoolDomainException {

    public SchaetzdurchfuehrungZugriffVerweigertException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "SCHAETZDURCHFUEHRUNG_ZUGRIFF_VERWEIGERT";
    }
}
