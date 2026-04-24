package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.InviteLinkToken;

public interface SchaetzdurchfuehrungAbfragenUseCase {
    SchaetzdurchfuehrungDetails fuerInviteToken(InviteLinkToken token);
}
