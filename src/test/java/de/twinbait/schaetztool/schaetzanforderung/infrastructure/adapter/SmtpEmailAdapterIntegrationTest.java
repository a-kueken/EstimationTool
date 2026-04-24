package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.EmailVersandPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLink;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLinkToken;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.time.Duration;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integrationstests für SmtpEmailAdapter (EmailVersandPort).
 * Verwendet GreenMail als Mock-SMTP-Server.
 * Validates: Requirements 4.4
 */
@SpringBootTest
@ActiveProfiles("test")
@Epic("Infrastructure Adapter")
@Feature("E-Mail/Excel")
@Severity(SeverityLevel.CRITICAL)
class SmtpEmailAdapterIntegrationTest {

    private static final int SMTP_PORT = 3025;

    private static GreenMail greenMail;

    @BeforeAll
    static void startMailServer() {
        greenMail = new GreenMail(new ServerSetup(SMTP_PORT, "localhost", "smtp"));
        greenMail.start();
    }

    @AfterAll
    static void stopMailServer() {
        if (greenMail != null) {
            greenMail.stop();
        }
    }

    @BeforeEach
    void resetMailServer() {
        greenMail.reset();
    }

    @DynamicPropertySource
    static void mailProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> SMTP_PORT);
    }

    @Autowired
    private EmailVersandPort emailVersandPort;

    // ── Hilfsmethoden ────────────────────────────────────────────────────

    private InviteLink erstelleInviteLink(String token) {
        return new InviteLink(
                new InviteLinkToken(token),
                LocalDateTime.now(),
                Duration.ofDays(7)
        );
    }

    // ── Tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("E-Mail wird an korrekten Empfänger gesendet")
    void inviteLinkVersenden_sendetAnKorrektenEmpfaenger() throws Exception {
        // Arrange
        EmailAdresse empfaenger = new EmailAdresse("schaetzer@example.com");
        InviteLink link = erstelleInviteLink("abc123token");
        String projektName = "Webshop Relaunch";

        // Act
        emailVersandPort.inviteLinkVersenden(empfaenger, link, projektName);

        // Assert
        MimeMessage[] empfangeneNachrichten = greenMail.getReceivedMessages();
        assertThat(empfangeneNachrichten).hasSize(1);
        assertThat(empfangeneNachrichten[0].getAllRecipients()[0].toString())
                .isEqualTo("schaetzer@example.com");
    }

    @Test
    @DisplayName("E-Mail enthält den Projektnamen im Inhalt")
    void inviteLinkVersenden_enthaeltProjektname() throws Exception {
        // Arrange
        EmailAdresse empfaenger = new EmailAdresse("tester@example.com");
        InviteLink link = erstelleInviteLink("token456");
        String projektName = "CRM Migration";

        // Act
        emailVersandPort.inviteLinkVersenden(empfaenger, link, projektName);

        // Assert
        MimeMessage[] nachrichten = greenMail.getReceivedMessages();
        assertThat(nachrichten).hasSize(1);
        String inhalt = nachrichten[0].getContent().toString();
        assertThat(inhalt).contains("CRM Migration");
    }

    @Test
    @DisplayName("E-Mail enthält den Invite-Link-Token")
    void inviteLinkVersenden_enthaeltInviteLinkToken() throws Exception {
        // Arrange
        EmailAdresse empfaenger = new EmailAdresse("dev@example.com");
        InviteLink link = erstelleInviteLink("secure-token-789");
        String projektName = "Mobile App";

        // Act
        emailVersandPort.inviteLinkVersenden(empfaenger, link, projektName);

        // Assert
        MimeMessage[] nachrichten = greenMail.getReceivedMessages();
        assertThat(nachrichten).hasSize(1);
        String inhalt = nachrichten[0].getContent().toString();
        assertThat(inhalt).contains("secure-token-789");
    }

    @Test
    @DisplayName("E-Mail hat einen aussagekräftigen Betreff")
    void inviteLinkVersenden_hatAussagekraeftigenBetreff() throws Exception {
        // Arrange
        EmailAdresse empfaenger = new EmailAdresse("pm@example.com");
        InviteLink link = erstelleInviteLink("betreff-token");
        String projektName = "API Gateway";

        // Act
        emailVersandPort.inviteLinkVersenden(empfaenger, link, projektName);

        // Assert
        MimeMessage[] nachrichten = greenMail.getReceivedMessages();
        assertThat(nachrichten).hasSize(1);
        String betreff = nachrichten[0].getSubject();
        assertThat(betreff).isNotNull().isNotBlank();
        assertThat(betreff).containsIgnoringCase("API Gateway");
    }
}
