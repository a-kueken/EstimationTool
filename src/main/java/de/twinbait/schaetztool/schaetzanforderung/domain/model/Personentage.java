package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import java.math.BigDecimal;

/**
 * Value Object für Aufwandsschätzungen in Personentagen.
 * Personentage sind nicht-negativ und unterstützen Addition.
 */
public record Personentage(BigDecimal wert) implements Comparable<Personentage> {

    public static final Personentage ZERO = new Personentage(BigDecimal.ZERO);

    public Personentage {
        if (wert == null) {
            throw new IllegalArgumentException("Personentage dürfen nicht null sein");
        }
        if (wert.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Personentage dürfen nicht negativ sein");
        }
    }

    /**
     * Addiert zwei Personentage-Werte.
     */
    public Personentage addieren(Personentage andere) {
        return new Personentage(this.wert.add(andere.wert));
    }

    @Override
    public int compareTo(Personentage other) {
        return this.wert.compareTo(other.wert);
    }
}
