package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

import java.util.List;

/**
 * Mapper zwischen Schaetzanforderung-Domain-Modell und JPA-Entities.
 */
public final class SchaetzanforderungJpaMapper {

    private SchaetzanforderungJpaMapper() {
    }

    public static Schaetzanforderung toDomain(SchaetzanforderungJpaEntity entity) {
        List<Anforderungsgruppe> gruppen = entity.getGruppen().stream()
                .map(SchaetzanforderungJpaMapper::gruppeToDomain)
                .toList();

        List<EmailAdresse> schaetzerEmails = entity.getSchaetzerEmails().stream()
                .map(EmailAdresse::new)
                .toList();

        return new Schaetzanforderung(
                new SchaetzanforderungId(entity.getId()),
                new ProjektId(entity.getProjektId()),
                new BenutzerId(entity.getProjektmanagerId()),
                entity.getBezeichnung(),
                SchaetzanforderungStatus.valueOf(entity.getStatus()),
                entity.getErstelltAm(),
                gruppen,
                schaetzerEmails
        );
    }

    public static SchaetzanforderungJpaEntity toEntity(Schaetzanforderung domain) {
        SchaetzanforderungJpaEntity entity = new SchaetzanforderungJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setProjektId(domain.getProjektId().wert());
        entity.setProjektmanagerId(domain.getProjektmanagerId().wert());
        entity.setBezeichnung(domain.getBezeichnung());
        entity.setStatus(domain.getStatus().name());
        entity.setErstelltAm(domain.getErstelltAm());

        List<AnforderungsgruppeJpaEntity> gruppenEntities = domain.getGruppen().stream()
                .map(SchaetzanforderungJpaMapper::gruppeToEntity)
                .toList();
        entity.setGruppen(new java.util.ArrayList<>(gruppenEntities));

        List<String> emails = domain.getSchaetzerEmails().stream()
                .map(EmailAdresse::wert)
                .toList();
        entity.setSchaetzerEmails(new java.util.ArrayList<>(emails));

        return entity;
    }

    private static Anforderungsgruppe gruppeToDomain(AnforderungsgruppeJpaEntity entity) {
        List<Anforderung> anforderungen = entity.getAnforderungen().stream()
                .map(SchaetzanforderungJpaMapper::anforderungToDomain)
                .toList();

        return new Anforderungsgruppe(
                new AnforderungsgruppeId(entity.getId()),
                entity.getBezeichnung(),
                entity.getBeschreibung(),
                entity.getReihenfolge(),
                anforderungen
        );
    }

    private static AnforderungsgruppeJpaEntity gruppeToEntity(Anforderungsgruppe domain) {
        AnforderungsgruppeJpaEntity entity = new AnforderungsgruppeJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setBezeichnung(domain.getBezeichnung());
        entity.setBeschreibung(domain.getBeschreibung());
        entity.setReihenfolge(domain.getReihenfolge());

        List<AnforderungJpaEntity> anforderungEntities = domain.getAnforderungen().stream()
                .map(SchaetzanforderungJpaMapper::anforderungToEntity)
                .toList();
        entity.setAnforderungen(new java.util.ArrayList<>(anforderungEntities));

        return entity;
    }

    private static Anforderung anforderungToDomain(AnforderungJpaEntity entity) {
        Personentage finalerWert = entity.getFinalerWert() != null
                ? new Personentage(entity.getFinalerWert())
                : null;

        return new Anforderung(
                new AnforderungId(entity.getId()),
                entity.getBezeichnung(),
                entity.getBeschreibung(),
                entity.getReihenfolge(),
                finalerWert
        );
    }

    private static AnforderungJpaEntity anforderungToEntity(Anforderung domain) {
        AnforderungJpaEntity entity = new AnforderungJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setBezeichnung(domain.getBezeichnung());
        entity.setBeschreibung(domain.getBeschreibung());
        entity.setReihenfolge(domain.getReihenfolge());
        entity.setFinalerWert(domain.getFinalerWert() != null ? domain.getFinalerWert().wert() : null);
        return entity;
    }
}
