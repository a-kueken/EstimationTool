package de.twinbait.schaetztool.projekt.domain.model;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetztoolDomainException;

public class ProjektZugriffVerweigertException extends SchaetztoolDomainException {

    public ProjektZugriffVerweigertException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "PROJEKT_ZUGRIFF_VERWEIGERT";
    }
}
