package de.twinbait.schaetztool.schaetzanforderung.presentation.api;

import java.util.List;

public record SchaetzerHinzufuegenRequest(List<String> emails) {
}
