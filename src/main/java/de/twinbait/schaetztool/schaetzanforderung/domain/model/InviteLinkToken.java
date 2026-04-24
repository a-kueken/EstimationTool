package de.twinbait.schaetztool.schaetzanforderung.domain.model;

/**
 * Value Object für ein Invite-Link-Token.
 */
public record InviteLinkToken(String wert) {
    public InviteLinkToken {
        if (wert == null || wert.isBlank()) {
            throw new IllegalArgumentException("Token darf nicht leer sein");
        }
    }
}
