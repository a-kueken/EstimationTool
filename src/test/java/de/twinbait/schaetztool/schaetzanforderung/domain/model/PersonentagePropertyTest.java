package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.Example;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Tag;
import net.jqwik.api.constraints.BigRange;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Tests für das Value Object Personentage.
 * <p>
 * <b>Validates: Requirements 5.4, 8.5</b>
 * <p>
 * Property 1: Personentage-Arithmetik ist konsistent —
 * Addition ist kommutativ, assoziativ, ZERO ist neutrales Element,
 * und das Ergebnis ist stets ein gültiger (nicht-negativer) Personentage-Wert.
 */
@Epic("Schaetzanforderung Domain")
@Feature("Value Objects")
class PersonentagePropertyTest {

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 1: Personentage-Arithmetik ist konsistent")
    void additionIstKommutativ(
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal a,
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal b
    ) {
        var ptA = new Personentage(a);
        var ptB = new Personentage(b);

        assertThat(ptA.addieren(ptB)).isEqualTo(ptB.addieren(ptA));
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 1: Personentage-Arithmetik ist konsistent")
    void additionIstAssoziativ(
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal a,
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal b,
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal c
    ) {
        var ptA = new Personentage(a);
        var ptB = new Personentage(b);
        var ptC = new Personentage(c);

        assertThat(ptA.addieren(ptB).addieren(ptC))
                .isEqualTo(ptA.addieren(ptB.addieren(ptC)));
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 1: Personentage-Arithmetik ist konsistent")
    void zeroIstNeutralesElement(
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal a
    ) {
        var pt = new Personentage(a);

        assertThat(pt.addieren(Personentage.ZERO)).isEqualTo(pt);
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 1: Personentage-Arithmetik ist konsistent")
    void ergebnisIstImmerNichtNegativ(
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal a,
            @ForAll @BigRange(min = "0", max = "99999") BigDecimal b
    ) {
        var ptA = new Personentage(a);
        var ptB = new Personentage(b);

        Personentage ergebnis = ptA.addieren(ptB);

        assertThat(ergebnis.wert()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    // ── Property 2: Personentage lehnen ungültige Werte ab ──────────────
    // Validates: Requirements 5.2, 8.2

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 2: Personentage lehnen ungültige Werte ab")
    void negativeWerteWerdenAbgelehnt(
            @ForAll @BigRange(max = "-0.01") BigDecimal negativerWert
    ) {
        assertThatThrownBy(() -> new Personentage(negativerWert))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 2: Personentage lehnen ungültige Werte ab")
    void nullWertWirdAbgelehnt() {
        assertThatThrownBy(() -> new Personentage(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
