package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record FinalisierenRequest(Map<UUID, BigDecimal> finaleWerte) {
}
