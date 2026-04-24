package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Property-Based Tests für das Value Object EmailAdresse.
 * <p>
 * <b>Validates: Requirements 4.1</b>
 * <p>
 * Property 3: EmailAdresse-Normalisierung und -Validierung —
 * Gültige E-Mail-Strings werden auf Kleinbuchstaben normalisiert und getrimmt.
 * Ungültige E-Mail-Strings (ohne @, ohne Domain, etc.) werfen IllegalArgumentException.
 */
@Epic("Schaetzanforderung Domain")
@Feature("Value Objects")
class EmailAdressePropertyTest {

    // ── Normalisierung ──────────────────────────────────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void gueltigeEmailsWerdenAufKleinbuchstabenNormalisiert(
            @ForAll("gueltigeEmails") String email
    ) {
        var adresse = new EmailAdresse(email);

        assertThat(adresse.wert()).isEqualTo(adresse.wert().toLowerCase());
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void gueltigeEmailsWerdenGetrimmt(
            @ForAll("gueltigeEmails") String email
    ) {
        var mitWhitespace = "  " + email + "  ";
        var adresse = new EmailAdresse(mitWhitespace);

        assertThat(adresse.wert()).doesNotStartWith(" ");
        assertThat(adresse.wert()).doesNotEndWith(" ");
    }

    // ── Validierung: ungültige Eingaben ─────────────────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void emailsOhneAtZeichenWerdenAbgelehnt(
            @ForAll("stringsOhneAt") String ohneAt
    ) {
        assertThatThrownBy(() -> new EmailAdresse(ohneAt))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void emailsOhneDomainWerdenAbgelehnt(
            @ForAll("emailsOhneDomain") String ohneDomain
    ) {
        assertThatThrownBy(() -> new EmailAdresse(ohneDomain))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void nullWertWirdAbgelehnt() {
        assertThatThrownBy(() -> new EmailAdresse(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Example
    @Tag("Feature: schaetztool, Property 3: EmailAdresse-Normalisierung und -Validierung")
    void leererStringWirdAbgelehnt() {
        assertThatThrownBy(() -> new EmailAdresse(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ── Generatoren ─────────────────────────────────────────────────────

    @Provide
    Arbitrary<String> gueltigeEmails() {
        var localPart = Arbitraries.strings()
                .withCharRange('a', 'z')
                .withChars('.', '-', '_')
                .ofMinLength(1).ofMaxLength(10)
                .filter(s -> s.matches("^[a-z][a-z._-]*[a-z0-9]$") || s.matches("^[a-z]$"));

        var domain = Arbitraries.strings()
                .withCharRange('a', 'z')
                .ofMinLength(2).ofMaxLength(8);

        var tld = Arbitraries.of("com", "de", "org", "net", "io");

        return Combinators.combine(localPart, domain, tld)
                .as((l, d, t) -> l + "@" + d + "." + t)
                .filter(e -> e.matches("^[\\w._-]+@[a-z]+\\.[a-z]{2,}$"));
    }

    @Provide
    Arbitrary<String> stringsOhneAt() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .withChars('.', '-', '_')
                .ofMinLength(1).ofMaxLength(20)
                .filter(s -> !s.contains("@"));
    }

    @Provide
    Arbitrary<String> emailsOhneDomain() {
        return Arbitraries.strings()
                .withCharRange('a', 'z')
                .ofMinLength(1).ofMaxLength(10)
                .map(local -> local + "@");
    }
}
