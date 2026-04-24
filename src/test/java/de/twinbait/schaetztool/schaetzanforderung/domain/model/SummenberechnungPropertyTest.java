package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import net.jqwik.api.*;
import net.jqwik.api.constraints.BigRange;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.Size;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Property-Based Tests für Summenberechnung.
 * <p>
 * <b>Property 5: Summenberechnung ist korrekt</b> —
 * Gruppensummen und Gesamtsumme stimmen für Schätzer- und finale Werte.
 * <p>
 * <b>Validates: Requirements 5.4, 8.1, 8.5, 9.4, 13.3</b>
 */
@Epic("Schaetzanforderung Domain")
@Feature("Summenberechnung")
class SummenberechnungPropertyTest {

    // ── Finale Werte: Schaetzanforderung ─────────────────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 5: Summenberechnung ist korrekt")
    void gesamtsummeFinaleWerteIstSummeDerGruppensummen(
            @ForAll @Size(min = 1, max = 5) List<@BigRange(min = "0", max = "999") BigDecimal> werte1,
            @ForAll @Size(min = 1, max = 5) List<@BigRange(min = "0", max = "999") BigDecimal> werte2
    ) {
        var sa = erstelleSchaetzanforderungMitFinaleWerten(List.of(werte1, werte2));

        var gruppensummen = sa.gruppensummenFinaleWerte();
        var gesamtsumme = sa.gesamtsummeFinaleWerte();

        // Gesamtsumme = Summe aller Gruppensummen
        var erwarteteGesamtsumme = gruppensummen.values().stream()
                .reduce(Personentage.ZERO, Personentage::addieren);
        assertThat(gesamtsumme).isEqualTo(erwarteteGesamtsumme);
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 5: Summenberechnung ist korrekt")
    void gruppensummeIstSummeDerAnforderungenInGruppe(
            @ForAll @Size(min = 1, max = 5) List<@BigRange(min = "0", max = "999") BigDecimal> werte
    ) {
        var sa = erstelleSchaetzanforderungMitFinaleWerten(List.of(werte));

        var gruppe = sa.getGruppen().getFirst();
        var gruppensumme = gruppe.summeFinaleWerte();

        var erwarteteSumme = werte.stream()
                .map(Personentage::new)
                .reduce(Personentage.ZERO, Personentage::addieren);
        assertThat(gruppensumme).isEqualTo(erwarteteSumme);
    }

    // ── Schätzer-Werte: Schaetzdurchfuehrung ─────────────────────────────

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 5: Summenberechnung ist korrekt")
    void gesamtsummeSchaetzerWerteIstKorrekt(
            @ForAll @Size(min = 1, max = 10) List<@BigRange(min = "0", max = "999") BigDecimal> werte
    ) {
        var anforderungIds = new ArrayList<AnforderungId>();
        for (int i = 0; i < werte.size(); i++) {
            anforderungIds.add(new AnforderungId(UUID.randomUUID()));
        }

        var sd = new Schaetzdurchfuehrung(
                new SchaetzanforderungId(UUID.randomUUID()),
                new EmailAdresse("schaetzer@example.com"),
                anforderungIds
        );

        for (int i = 0; i < werte.size(); i++) {
            sd.schaetzwertEintragen(anforderungIds.get(i), new Personentage(werte.get(i)), null);
        }

        var erwarteteSumme = werte.stream()
                .map(Personentage::new)
                .reduce(Personentage.ZERO, Personentage::addieren);
        assertThat(sd.gesamtsumme()).isEqualTo(erwarteteSumme);
    }

    @Property(tries = 100)
    @Tag("Feature: schaetztool, Property 5: Summenberechnung ist korrekt")
    void gruppensummenSchaetzerWerteSindKorrekt(
            @ForAll @Size(min = 1, max = 3) List<@BigRange(min = "0", max = "999") BigDecimal> werte1,
            @ForAll @Size(min = 1, max = 3) List<@BigRange(min = "0", max = "999") BigDecimal> werte2
    ) {
        // Erstelle Schaetzanforderung mit 2 Gruppen
        var sa = new Schaetzanforderung(
                new ProjektId(UUID.randomUUID()),
                new BenutzerId(UUID.randomUUID()),
                "Test"
        );
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 1", null, 1));
        sa.gruppeHinzufuegen(new Anforderungsgruppe("Gruppe 2", null, 2));

        var gruppe1 = sa.getGruppen().get(0);
        var gruppe2 = sa.getGruppen().get(1);

        var alleAnforderungIds = new ArrayList<AnforderungId>();

        for (int i = 0; i < werte1.size(); i++) {
            var anf = new Anforderung("Anf " + i, null, i);
            sa.anforderungHinzufuegen(gruppe1.getId(), anf);
            alleAnforderungIds.add(anf.getId());
        }
        for (int i = 0; i < werte2.size(); i++) {
            var anf = new Anforderung("Anf " + (werte1.size() + i), null, i);
            sa.anforderungHinzufuegen(gruppe2.getId(), anf);
            alleAnforderungIds.add(anf.getId());
        }

        // Erstelle Schaetzdurchfuehrung
        var sd = new Schaetzdurchfuehrung(
                sa.getId(),
                new EmailAdresse("schaetzer@example.com"),
                alleAnforderungIds
        );

        // Trage Werte ein
        int idx = 0;
        for (var wert : werte1) {
            sd.schaetzwertEintragen(alleAnforderungIds.get(idx++), new Personentage(wert), null);
        }
        for (var wert : werte2) {
            sd.schaetzwertEintragen(alleAnforderungIds.get(idx++), new Personentage(wert), null);
        }

        // Prüfe Gruppensummen
        var gruppensummen = sd.gruppensummen(sa);

        var erwarteteSumme1 = werte1.stream()
                .map(Personentage::new)
                .reduce(Personentage.ZERO, Personentage::addieren);
        var erwarteteSumme2 = werte2.stream()
                .map(Personentage::new)
                .reduce(Personentage.ZERO, Personentage::addieren);

        assertThat(gruppensummen.get(gruppe1.getId())).isEqualTo(erwarteteSumme1);
        assertThat(gruppensummen.get(gruppe2.getId())).isEqualTo(erwarteteSumme2);

        // Gesamtsumme = Summe aller Gruppensummen
        assertThat(sd.gesamtsumme()).isEqualTo(erwarteteSumme1.addieren(erwarteteSumme2));
    }

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private Schaetzanforderung erstelleSchaetzanforderungMitFinaleWerten(
            List<List<BigDecimal>> werteProGruppe) {
        var sa = new Schaetzanforderung(
                new ProjektId(UUID.randomUUID()),
                new BenutzerId(UUID.randomUUID()),
                "Test"
        );

        // Bringe in Status GESCHAETZT für finaleWerteEintragen
        sa.schaetzerHinzufuegen(List.of(new EmailAdresse("schaetzer@example.com")));

        var finaleWerte = new HashMap<AnforderungId, Personentage>();

        for (int g = 0; g < werteProGruppe.size(); g++) {
            var gruppe = new Anforderungsgruppe("Gruppe " + g, null, g);
            sa.gruppeHinzufuegen(gruppe);

            for (int a = 0; a < werteProGruppe.get(g).size(); a++) {
                var anforderung = new Anforderung("Anf " + g + "." + a, null, a);
                sa.anforderungHinzufuegen(gruppe.getId(), anforderung);
                finaleWerte.put(anforderung.getId(), new Personentage(werteProGruppe.get(g).get(a)));
            }
        }

        sa.starten();
        sa.aufGeschaetztSetzen();
        sa.finaleWerteEintragen(finaleWerte);

        return sa;
    }
}
