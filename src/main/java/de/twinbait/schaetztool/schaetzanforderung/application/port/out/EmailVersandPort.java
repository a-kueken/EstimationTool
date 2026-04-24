package de.twinbait.schaetztool.schaetzanforderung.application.port.out;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLink;

/**
 * Output Port für den E-Mail-Versand.
 */
public interface EmailVersandPort {

    void inviteLinkVersenden(EmailAdresse empfaenger, InviteLink link, String projektName);
}
