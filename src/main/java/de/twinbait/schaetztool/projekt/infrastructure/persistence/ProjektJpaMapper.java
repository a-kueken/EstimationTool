package de.twinbait.schaetztool.projekt.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;

/**
 * Mapper zwischen Projekt-Domain-Modell und JPA-Entity.
 */
public final class ProjektJpaMapper {

    private ProjektJpaMapper() {
    }

    public static Projekt toDomain(ProjektJpaEntity entity) {
        return new Projekt(
                new ProjektId(entity.getId()),
                entity.getName(),
                entity.getBeschreibung(),
                entity.getKunde(),
                new BenutzerId(entity.getProjektmanagerId()),
                entity.getErstelltAm()
        );
    }

    public static ProjektJpaEntity toEntity(Projekt domain) {
        ProjektJpaEntity entity = new ProjektJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setName(domain.getName());
        entity.setBeschreibung(domain.getBeschreibung());
        entity.setKunde(domain.getKunde());
        entity.setProjektmanagerId(domain.getProjektmanagerId().wert());
        entity.setErstelltAm(domain.getErstelltAm());
        return entity;
    }
}
