package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Mapper zwischen Schaetzdurchfuehrung-Domain-Modell und JPA-Entity.
 */
public final class SchaetzdurchfuehrungJpaMapper {

    private SchaetzdurchfuehrungJpaMapper() {
    }

    public static Schaetzdurchfuehrung toDomain(SchaetzdurchfuehrungJpaEntity entity) {
        InviteLink inviteLink = new InviteLink(
                new InviteLinkToken(entity.getInviteToken()),
                entity.getInviteErstelltAm(),
                InviteLink.STANDARD_GUELTIGKEIT
        );

        Map<AnforderungId, Schaetzposition> schaetzpositionen = new LinkedHashMap<>();
        for (SchaetzpositionJpaEntity pos : entity.getSchaetzpositionen()) {
            AnforderungId anforderungId = new AnforderungId(pos.getAnforderungId());
            Schaetzposition schaetzposition = new Schaetzposition(
                    new Personentage(pos.getWert()),
                    pos.getKommentar()
            );
            schaetzpositionen.put(anforderungId, schaetzposition);
        }

        List<AnforderungId> anforderungIds = entity.getAnforderungIds().stream()
                .map(AnforderungId::new)
                .toList();

        return new Schaetzdurchfuehrung(
                new SchaetzdurchfuehrungId(entity.getId()),
                new SchaetzanforderungId(entity.getSchaetzanforderungId()),
                new EmailAdresse(entity.getSchaetzerEmail()),
                inviteLink,
                SchaetzdurchfuehrungStatus.valueOf(entity.getStatus()),
                schaetzpositionen,
                anforderungIds
        );
    }

    public static SchaetzdurchfuehrungJpaEntity toEntity(Schaetzdurchfuehrung domain) {
        SchaetzdurchfuehrungJpaEntity entity = new SchaetzdurchfuehrungJpaEntity();
        entity.setId(domain.getId().wert());
        entity.setSchaetzanforderungId(domain.getSchaetzanforderungId().wert());
        entity.setSchaetzerEmail(domain.getSchaetzerEmail().wert());
        entity.setInviteToken(domain.getInviteLink().token().wert());
        entity.setInviteErstelltAm(domain.getInviteLink().erstelltAm());
        entity.setStatus(domain.getStatus().name());

        List<SchaetzpositionJpaEntity> positionEntities = new ArrayList<>();
        for (Map.Entry<AnforderungId, Schaetzposition> entry : domain.getSchaetzpositionen().entrySet()) {
            SchaetzpositionJpaEntity posEntity = new SchaetzpositionJpaEntity();
            posEntity.setAnforderungId(entry.getKey().wert());
            posEntity.setWert(entry.getValue().wert().wert());
            posEntity.setKommentar(entry.getValue().kommentar());
            positionEntities.add(posEntity);
        }
        entity.setSchaetzpositionen(positionEntities);

        List<UUID> anforderungIdUuids = domain.getAnforderungIds().stream()
                .map(AnforderungId::wert)
                .collect(Collectors.toCollection(ArrayList::new));
        entity.setAnforderungIds(anforderungIdUuids);

        return entity;
    }
}
