package de.twinbait.schaetztool.identitaet.presentation.api;

import java.util.UUID;

public record AnmeldenResponse(UUID benutzerId, String email, String rolle) {
}
