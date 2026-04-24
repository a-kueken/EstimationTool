package de.twinbait.schaetztool.schaetzanforderung.infrastructure.adapter;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.EmailVersandPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLink;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Adapter für den E-Mail-Versand mittels Spring Mail (SMTP).
 * Implementiert den EmailVersandPort aus der Application-Schicht.
 */
@Component
public class SmtpEmailAdapter implements EmailVersandPort {

    private static final String ABSENDER = "noreply@schaetztool.de";

    private final JavaMailSender mailSender;

    public SmtpEmailAdapter(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void inviteLinkVersenden(EmailAdresse empfaenger, InviteLink link, String projektName) {
        SimpleMailMessage nachricht = new SimpleMailMessage();
        nachricht.setFrom(ABSENDER);
        nachricht.setTo(empfaenger.wert());
        nachricht.setSubject("Einladung zur Schätzung: " + projektName);
        nachricht.setText(
                "Hallo,\n\n"
                + "Sie wurden zur Aufwandsschätzung für das Projekt \"" + projektName + "\" eingeladen.\n\n"
                + "Bitte öffnen Sie den folgenden Link, um Ihre Schätzung abzugeben:\n"
                + "/invite/" + link.token().wert() + "\n\n"
                + "Mit freundlichen Grüßen,\n"
                + "Ihr Schätztool"
        );
        mailSender.send(nachricht);
    }
}
