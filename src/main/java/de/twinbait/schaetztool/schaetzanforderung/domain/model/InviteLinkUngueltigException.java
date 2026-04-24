package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class InviteLinkUngueltigException extends SchaetztoolDomainException {

    public InviteLinkUngueltigException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "INVITE_LINK_UNGUELTIG";
    }
}
