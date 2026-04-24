package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.Example;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Tag;
import net.jqwik.api.constraints.LongRange;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Tests für das Value Object InviteLink.
 * <p>
 * <b>Validates: Requirements 12.3</b>
 * <p>
 * Property 4: InviteLink-Ablauf nach 7 Tagen —
 * {@code istAbgelaufen()} liefert genau dann {@code true}, wenn die Differenz
 * zwischen dem aktuellen Zeitpunkt und {@code erstelltAm} die
 * {@code gueltigkeitsdauer} (Standard: 7 Tage) überschreitet.
 */
@Epic("Schaetzanforderung Domain")
@Feature("Value Objects")
class InviteLinkPropertyTest {

    // ── Beispiel-Tests ──────────────────────────────────────────────────

    @Example
    @Tag("Feature: schaetztool, Property 4: InviteLink-Ablauf nach 7 Tagen")
    void linkErstelltVor8TagenIstAbgelaufen() {
        var link = new InviteLink(
                new InviteLinkToken("test-token"),
                LocalDateTime.now().minusDays(8),
                InviteLink.STANDARD_GUELTIGKEIT
        );

        assertThat(link.istAbgelaufen()).isTrue();
    }

    @Example
    @Tag("Feature: schaetztool, Property 4: InviteLink-Ablauf nach 7 Tagen")
    void linkErstelltVor6TagenIstNichtAbgelaufen() {
        var link = new InviteLink(
                new InviteLinkToken("test-token"),
                LocalDateTime.now().minusDays(6),
                InviteLink.STANDARD_GUELTIGKEIT
        );

        assertThat(link.istAbgelaufen()).isFalse();
    }

    @Example
    @Tag("Feature: schaetztool, Property 4: InviteLink-Ablauf nach 7 Tagen")
    void standardGueltigkeitIst7Tage() {
        assertThat(InviteLink.STANDARD_GUELTIGKEIT).isEqualTo(Duration.ofDays(7));
    }

    // ── Property-Tests ──────────────────────────────────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 4: InviteLink-Ablauf nach 7 Tagen")
    void linkMitZeitpunktNachAblaufIstAbgelaufen(
            @ForAll @LongRange(min = 1, max = 365) long tageUeberAblauf,
            @ForAll @LongRange(min = 1, max = 30) long gueltigkeitsTage
    ) {
        Duration gueltigkeitsdauer = Duration.ofDays(gueltigkeitsTage);
        LocalDateTime erstelltAm = LocalDateTime.now()
                .minus(gueltigkeitsdauer)
                .minusDays(tageUeberAblauf);

        var link = new InviteLink(
                new InviteLinkToken("token-" + tageUeberAblauf),
                erstelltAm,
                gueltigkeitsdauer
        );

        assertThat(link.istAbgelaufen()).isTrue();
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 4: InviteLink-Ablauf nach 7 Tagen")
    void linkMitZeitpunktVorAblaufIstNichtAbgelaufen(
            @ForAll @LongRange(min = 1, max = 30) long gueltigkeitsTage,
            @ForAll @LongRange(min = 1, max = 100) long stundenVorAblauf
    ) {
        Duration gueltigkeitsdauer = Duration.ofDays(gueltigkeitsTage);
        // erstelltAm so setzen, dass noch stundenVorAblauf Stunden übrig sind
        LocalDateTime erstelltAm = LocalDateTime.now()
                .minus(gueltigkeitsdauer)
                .plusHours(stundenVorAblauf);

        var link = new InviteLink(
                new InviteLinkToken("token-valid"),
                erstelltAm,
                gueltigkeitsdauer
        );

        assertThat(link.istAbgelaufen()).isFalse();
    }
}
