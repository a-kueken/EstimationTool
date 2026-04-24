package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Abstrakte Basis-Exception für alle domänenspezifischen Fehler im Schätztool.
 */
public abstract class SchaetztoolDomainException extends RuntimeException {

    protected SchaetztoolDomainException(String message) {
        super(message);
    }

    /**
     * Liefert den Fehlercode für die HTTP-Fehlerantwort.
     * Standardmäßig wird der Klassenname in UPPER_SNAKE_CASE konvertiert.
     */
    public abstract String getFehlerCode();
}
