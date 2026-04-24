package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Value Object für E-Mail-Adressen.
 * Normalisiert auf Kleinbuchstaben und trimmt Whitespace.
 * Validiert das Format (muss @ und Domain enthalten).
 */
public record EmailAdresse(String wert) {

    private static final String EMAIL_REGEX = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    public EmailAdresse {
        if (wert == null || wert.isBlank()) {
            throw new IllegalArgumentException("E-Mail-Adresse darf nicht leer sein");
        }
        wert = wert.trim().toLowerCase();
        if (!wert.matches(EMAIL_REGEX)) {
            throw new IllegalArgumentException("Ungültige E-Mail-Adresse: " + wert);
        }
    }
}
