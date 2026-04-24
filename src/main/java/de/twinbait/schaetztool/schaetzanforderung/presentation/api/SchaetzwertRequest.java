package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.math.BigDecimal;
import java.util.UUID;

public record SchaetzwertRequest(UUID anforderungId, BigDecimal wert, String kommentar) {
}
