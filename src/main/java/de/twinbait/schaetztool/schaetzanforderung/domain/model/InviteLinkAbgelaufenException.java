package de.twinbait.schaetztool.schaetzanforderung.domain.model;

public class InviteLinkAbgelaufenException extends SchaetztoolDomainException {

    public InviteLinkAbgelaufenException(String message) {
        super(message);
    }

    @Override
    public String getFehlerCode() {
        return "INVITE_LINK_ABGELAUFEN";
    }
}
