package de.twinbait.schaetztool.identitaet.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import io.qameta.allure.Epic;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import io.qameta.allure.Epic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für JpaBenutzerRepository (BenutzerPersistenzPort).
 * Validates: Requirements 1.1-1.4, 2.1-2.4, 3.1-3.4
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Epic("Infrastructure Persistence")
@Severity(SeverityLevel.CRITICAL)
class JpaBenutzerRepositoryIntegrationTest {

    @Autowired
    private BenutzerPersistenzPort benutzerPersistenzPort;

    @Test
    @DisplayName("Speichern und Finden mit ID liefert gespeicherten Benutzer")
    void speichern_undFindeMitId_liefertGespeichertenBenutzer() {
        Benutzer benutzer = new Benutzer(
                new EmailAdresse("pm@example.com"),
                "$2a$10$hashedpassword",
                Rolle.PROJEKTMANAGER
        );

        benutzerPersistenzPort.speichern(benutzer);

        var gefunden = benutzerPersistenzPort.findeMitId(benutzer.getId());
        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getEmail().wert()).isEqualTo("pm@example.com");
        assertThat(gefunden.get().getPasswortHash()).isEqualTo("$2a$10$hashedpassword");
        assertThat(gefunden.get().getRolle()).isEqualTo(Rolle.PROJEKTMANAGER);
    }

    @Test
    @DisplayName("findeMitEmail liefert richtigen Benutzer")
    void findeMitEmail_liefertRichtigenBenutzer() {
        EmailAdresse email = new EmailAdresse("schaetzer@example.com");
        Benutzer benutzer = new Benutzer(email, "$2a$10$hash", Rolle.SCHAETZER);
        benutzerPersistenzPort.speichern(benutzer);

        var gefunden = benutzerPersistenzPort.findeMitEmail(email);

        assertThat(gefunden).isPresent();
        assertThat(gefunden.get().getId()).isEqualTo(benutzer.getId());
        assertThat(gefunden.get().getRolle()).isEqualTo(Rolle.SCHAETZER);
    }

    @Test
    @DisplayName("findeMitEmail liefert leer bei unbekannter Email")
    void findeMitEmail_liefertLeerBeiUnbekannterEmail() {
        EmailAdresse unbekannteEmail = new EmailAdresse("unbekannt@example.com");

        assertThat(benutzerPersistenzPort.findeMitEmail(unbekannteEmail)).isEmpty();
    }
}
