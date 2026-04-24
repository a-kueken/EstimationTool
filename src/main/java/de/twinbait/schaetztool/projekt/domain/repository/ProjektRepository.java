package de.twinbait.schaetztool.projekt.domain.repository;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

import java.util.List;
import java.util.Optional;

/**
 * Repository-Interface für das Projekt-Aggregate.
 */
public interface ProjektRepository {

    void speichern(Projekt projekt);

    Optional<Projekt> findeMitId(ProjektId id);

    List<Projekt> findeAlleFuerProjektmanager(BenutzerId projektmanagerId);

    void loeschen(ProjektId id);
}
