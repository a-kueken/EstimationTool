package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Value Object für eine einzelne Schätzposition.
 * Enthält den geschätzten Aufwand in Personentagen und einen optionalen Kommentar.
 */
public record Schaetzposition(Personentage wert, String kommentar) {

    public Schaetzposition {
        if (wert == null) {
            throw new IllegalArgumentException("Schätzpositions-Wert darf nicht null sein");
        }
    }
}
