package de.twinbait.schaetztool.identitaet.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.identitaet.domain.model.Rolle;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;

/**
 * Mapper zwischen Benutzer-Domain-Modell und JPA-Entity.
 */
public final class BenutzerJpaMapper {

    private BenutzerJpaMapper() {
    }

    public static Benutzer toDomain(BenutzerJpaEntity entity) {
        return new Benutzer(
                new BenutzerId(entity.getId()),
                new EmailAdresse(entity.getEmail()),
                entity.getPasswortHash(),
                Rolle.valueOf(entity.getRolle()),
                entity.getErstelltAm()
        );
    }

    public static BenutzerJpaEntity toEntity(Benutzer domain) {
        BenutzerJpaEntity entity = new BenutzerJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setEmail(domain.getEmail().wert());
        entity.setPasswortHash(domain.getPasswortHash());
        entity.setRolle(domain.getRolle().name());
        entity.setErstelltAm(domain.getErstelltAm());
        return entity;
    }
}
