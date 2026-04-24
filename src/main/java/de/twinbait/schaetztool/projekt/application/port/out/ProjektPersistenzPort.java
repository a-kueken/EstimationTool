package de.twinbait.schaetztool.projekt.application.port.out;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

import java.util.List;
import java.util.Optional;

public interface ProjektPersistenzPort {
    void speichern(Projekt projekt);
    Optional<Projekt> findeMitId(ProjektId id);
    List<Projekt> findeAlleFuerProjektmanager(BenutzerId projektmanagerId);
    void loeschen(ProjektId id);
}
