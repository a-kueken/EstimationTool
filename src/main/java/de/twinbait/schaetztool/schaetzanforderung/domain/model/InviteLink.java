package de.twinbait.schaetztool.schaetzanforderung.domain.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Value Object für einen Invite-Link mit Ablauflogik.
 */
public record InviteLink(InviteLinkToken token, LocalDateTime erstelltAm, Duration gueltigkeitsdauer) {

    public static final Duration STANDARD_GUELTIGKEIT = Duration.ofDays(7);

    /**
     * Prüft, ob der Invite-Link abgelaufen ist.
     */
    public boolean istAbgelaufen() {
        return LocalDateTime.now().isAfter(erstelltAm.plus(gueltigkeitsdauer));
    }
}
