package de.twinbait.schaetztool.schaetzanforderung.domain.event;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.SchaetzanforderungId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Tests für Domain Events.
 * Validates: Requirements 4.2, 4.3, 7.1, 9.1
 */
@Epic("Schaetzanforderung Domain")
@Feature("Domain Events")
class DomainEventsTest {

    private static final SchaetzanforderungId ANFORDERUNG_ID =
            new SchaetzanforderungId(UUID.randomUUID());

    @Nested
    @DisplayName("SchaetzungGestartetEvent")
    class SchaetzungGestartetEventTests {

        @Test
        @DisplayName("Enthält Schätzanforderungs-ID, Schätzer-Emails und Zeitpunkt")
        void enthaeltAlleFelder() {
            var emails = List.of(
                    new EmailAdresse("a@test.de"),
                    new EmailAdresse("b@test.de")
            );
            var zeitpunkt = LocalDateTime.now();

            var event = new SchaetzungGestartetEvent(ANFORDERUNG_ID, emails, zeitpunkt);

            assertEquals(ANFORDERUNG_ID, event.schaetzanforderungId());
            assertEquals(2, event.schaetzerEmails().size());
            assertEquals(zeitpunkt, event.zeitpunkt());
        }
    }

    @Nested
    @DisplayName("AlleSchaetzungenAbgeschlossenEvent")
    class AlleSchaetzungenAbgeschlossenEventTests {

        @Test
        @DisplayName("Enthält Schätzanforderungs-ID und Zeitpunkt")
        void enthaeltAlleFelder() {
            var zeitpunkt = LocalDateTime.now();

            var event = new AlleSchaetzungenAbgeschlossenEvent(ANFORDERUNG_ID, zeitpunkt);

            assertEquals(ANFORDERUNG_ID, event.schaetzanforderungId());
            assertEquals(zeitpunkt, event.zeitpunkt());
        }
    }

    @Nested
    @DisplayName("SchaetzanforderungAbgeschlossenEvent")
    class SchaetzanforderungAbgeschlossenEventTests {

        @Test
        @DisplayName("Enthält Schätzanforderungs-ID und Zeitpunkt")
        void enthaeltAlleFelder() {
            var zeitpunkt = LocalDateTime.now();

            var event = new SchaetzanforderungAbgeschlossenEvent(ANFORDERUNG_ID, zeitpunkt);

            assertEquals(ANFORDERUNG_ID, event.schaetzanforderungId());
            assertEquals(zeitpunkt, event.zeitpunkt());
        }
    }
}
