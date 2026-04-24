package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzdurchfuehrungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaSchaetzdurchfuehrungRepository implements SchaetzdurchfuehrungPersistenzPort {

    private final SpringDataSchaetzdurchfuehrungRepository springDataRepository;

    public JpaSchaetzdurchfuehrungRepository(SpringDataSchaetzdurchfuehrungRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void speichern(Schaetzdurchfuehrung durchfuehrung) {
        springDataRepository.save(SchaetzdurchfuehrungJpaMapper.toEntity(durchfuehrung));
    }

    @Override
    public Optional<Schaetzdurchfuehrung> findeMitId(SchaetzdurchfuehrungId id) {
        return springDataRepository.findById(id.wert())
                .map(SchaetzdurchfuehrungJpaMapper::toDomain);
    }

    @Override
    public Optional<Schaetzdurchfuehrung> findeMitToken(InviteLinkToken token) {
        return springDataRepository.findByInviteToken(token.wert())
                .map(SchaetzdurchfuehrungJpaMapper::toDomain);
    }

    @Override
    public List<Schaetzdurchfuehrung> findeAlleFuerSchaetzanforderung(SchaetzanforderungId id) {
        return springDataRepository.findBySchaetzanforderungId(id.wert()).stream()
                .map(SchaetzdurchfuehrungJpaMapper::toDomain)
                .toList();
    }

    @Override
    public void loescheAlleFuerSchaetzanforderung(SchaetzanforderungId id) {
        springDataRepository.deleteBySchaetzanforderungId(id.wert());
    }
}
