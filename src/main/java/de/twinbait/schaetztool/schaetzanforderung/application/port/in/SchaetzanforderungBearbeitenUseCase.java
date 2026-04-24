package de.twinbait.schaetztool.schaetzanforderung.application.port.in;

public interface SchaetzanforderungBearbeitenUseCase {
    void bearbeiten(SchaetzanforderungBearbeitenCommand command);
}
