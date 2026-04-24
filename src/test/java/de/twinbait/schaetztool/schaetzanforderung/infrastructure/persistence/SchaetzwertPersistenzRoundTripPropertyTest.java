package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import net.jqwik.api.*;
import net.jqwik.spring.JqwikSpringSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Test für Schätzwert-Persistenz (Round-Trip).
 * <p>
 * <b>Validates: Requirements 5.2, 5.3, 12.6</b>
 * <p>
 * Property 14: Schätzwert-Persistenz (Round-Trip) —
 * Für alle gültigen Personentage-Werte und optionalen Kommentare gilt:
 * Wenn ein Schätzer einen Wert für eine Anforderung einträgt und die
 * Schätzdurchführung anschließend erneut lädt, sind der eingetragene Wert
 * und der Kommentar identisch mit den ursprünglich eingegebenen Daten.
 */
@JqwikSpringSupport
@SpringBootTest
@ActiveProfiles("test")
@Epic("Infrastructure Persistence")
@Feature("Schätzwert-Persistenz")
@Severity(SeverityLevel.CRITICAL)
class SchaetzwertPersistenzRoundTripPropertyTest {

    @Autowired
    private ProjektPersistenzPort projektPersistenzPort;

    @Autowired
    private SchaetzanforderungPersistenzPort schaetzanforderungPersistenzPort;

    @Autowired
    private SchaetzdurchfuehrungPersistenzPort schaetzdurchfuehrungPersistenzPort;

    @Property(tries = 10)
    @DirtiesContext
    @Tag("Feature: schaetztool, Property 14: Schätzwert-Persistenz (Round-Trip)")
    void gespeicherteUndGeladeneSchaetzwerteUndKommentareSindIdentisch(
            @ForAll("personentageWerte") List<BigDecimal> werte,
            @ForAll("kommentare") List<String> kommentare
    ) {
        // Arrange: Projekt erstellen und speichern
        BenutzerId projektmanagerId = new BenutzerId(UUID.randomUUID());
        Projekt projekt = new Projekt("Roundtrip-Projekt", "Beschreibung", "Testkunde", projektmanagerId);
        ProjektId projektId = projekt.getId();
        projektPersistenzPort.speichern(projekt);

        // Schaetzanforderung mit Anforderungen erstellen
        Schaetzanforderung sa = new Schaetzanforderung(projektId, projektmanagerId, "Roundtrip-Schätzanforderung");
        int anzahlAnforderungen = werte.size();

        Anforderungsgruppe gruppe = new Anforderungsgruppe("Testgruppe", "Beschreibung", 1);
        List<AnforderungId> anforderungIds = new ArrayList<>();
        for (int i = 0; i < anzahlAnforderungen; i++) {
            Anforderung anforderung = new Anforderung("Anforderung " + (i + 1), "Beschreibung " + (i + 1), i + 1);
            gruppe.anforderungHinzufuegen(anforderung);
            anforderungIds.add(anforderung.getId());
        }
        sa.gruppeHinzufuegen(gruppe);
        schaetzanforderungPersistenzPort.speichern(sa);

        // Schaetzdurchfuehrung erstellen und Werte eintragen
        EmailAdresse schaetzerEmail = new EmailAdresse("roundtrip-schaetzer@example.com");
        Schaetzdurchfuehrung durchfuehrung = new Schaetzdurchfuehrung(
                sa.getId(), schaetzerEmail, anforderungIds);

        for (int i = 0; i < anzahlAnforderungen; i++) {
            Personentage pt = new Personentage(werte.get(i));
            String kommentar = i < kommentare.size() ? kommentare.get(i) : null;
            durchfuehrung.schaetzwertEintragen(anforderungIds.get(i), pt, kommentar);
        }

        // Act: Speichern und erneut laden (via ID)
        schaetzdurchfuehrungPersistenzPort.speichern(durchfuehrung);
        Schaetzdurchfuehrung geladenViaId = schaetzdurchfuehrungPersistenzPort
                .findeMitId(durchfuehrung.getId())
                .orElseThrow(() -> new AssertionError("Schaetzdurchfuehrung nicht via ID gefunden"));

        // Assert: Alle Personentage-Werte sind identisch (compareTo für Scale-Unterschiede)
        Map<AnforderungId, Schaetzposition> geladenePositionen = geladenViaId.getSchaetzpositionen();
        assertThat(geladenePositionen).hasSameSizeAs(durchfuehrung.getSchaetzpositionen());

        for (int i = 0; i < anzahlAnforderungen; i++) {
            AnforderungId anfId = anforderungIds.get(i);
            Schaetzposition original = durchfuehrung.getSchaetzpositionen().get(anfId);
            Schaetzposition geladen = geladenePositionen.get(anfId);

            assertThat(geladen)
                    .as("Schaetzposition für Anforderung %s muss vorhanden sein", anfId.wert())
                    .isNotNull();

            assertThat(geladen.wert().wert().compareTo(original.wert().wert()))
                    .as("Personentage-Wert für Anforderung %s: erwartet %s, geladen %s",
                            anfId.wert(), original.wert().wert(), geladen.wert().wert())
                    .isZero();

            assertThat(geladen.kommentar())
                    .as("Kommentar für Anforderung %s muss identisch sein", anfId.wert())
                    .isEqualTo(original.kommentar());
        }

        // Act: Auch via InviteLink-Token laden und prüfen
        InviteLinkToken token = durchfuehrung.getInviteLink().token();
        Schaetzdurchfuehrung geladenViaToken = schaetzdurchfuehrungPersistenzPort
                .findeMitToken(token)
                .orElseThrow(() -> new AssertionError("Schaetzdurchfuehrung nicht via Token gefunden"));

        Map<AnforderungId, Schaetzposition> tokenPositionen = geladenViaToken.getSchaetzpositionen();
        assertThat(tokenPositionen).hasSameSizeAs(durchfuehrung.getSchaetzpositionen());

        for (int i = 0; i < anzahlAnforderungen; i++) {
            AnforderungId anfId = anforderungIds.get(i);
            Schaetzposition original = durchfuehrung.getSchaetzpositionen().get(anfId);
            Schaetzposition geladenToken = tokenPositionen.get(anfId);

            assertThat(geladenToken)
                    .as("Schaetzposition (via Token) für Anforderung %s muss vorhanden sein", anfId.wert())
                    .isNotNull();

            assertThat(geladenToken.wert().wert().compareTo(original.wert().wert()))
                    .as("Personentage-Wert (via Token) für Anforderung %s: erwartet %s, geladen %s",
                            anfId.wert(), original.wert().wert(), geladenToken.wert().wert())
                    .isZero();

            assertThat(geladenToken.kommentar())
                    .as("Kommentar (via Token) für Anforderung %s muss identisch sein", anfId.wert())
                    .isEqualTo(original.kommentar());
        }
    }

    @Provide
    Arbitrary<List<BigDecimal>> personentageWerte() {
        Arbitrary<BigDecimal> wert = Arbitraries.oneOf(
                // Ganzzahlige Werte
                Arbitraries.integers().between(0, 200).map(BigDecimal::new),
                // Halbe Tage
                Arbitraries.integers().between(0, 400)
                        .map(i -> BigDecimal.valueOf(i).divide(BigDecimal.valueOf(2))),
                // Viertel-Tage (z.B. 1.25, 3.75)
                Arbitraries.integers().between(0, 800)
                        .map(i -> BigDecimal.valueOf(i).divide(BigDecimal.valueOf(4))),
                // Beliebige Dezimalwerte mit 2 Nachkommastellen
                Arbitraries.integers().between(0, 99999)
                        .map(i -> BigDecimal.valueOf(i, 2))
        );
        return wert.list().ofMinSize(1).ofMaxSize(8);
    }

    @Provide
    Arbitrary<List<String>> kommentare() {
        Arbitrary<String> kommentar = Arbitraries.oneOf(
                Arbitraries.just((String) null),
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(200),
                Arbitraries.of("Einfache Schätzung", "Komplex, benötigt Review",
                        "Abhängigkeit zu externem System", "")
        );
        return kommentar.list().ofMinSize(1).ofMaxSize(8);
    }
}
