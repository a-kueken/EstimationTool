package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import de.twinbait.schaetztool.schaetzanforderung.application.port.out.SchaetzanforderungPersistenzPort;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaSchaetzanforderungRepository implements SchaetzanforderungPersistenzPort {

    private final SpringDataSchaetzanforderungRepository springDataRepository;
    private final SpringDataSchaetzdurchfuehrungRepository springDataDurchfuehrungRepository;

    public JpaSchaetzanforderungRepository(
            SpringDataSchaetzanforderungRepository springDataRepository,
            SpringDataSchaetzdurchfuehrungRepository springDataDurchfuehrungRepository) {
        this.springDataRepository = springDataRepository;
        this.springDataDurchfuehrungRepository = springDataDurchfuehrungRepository;
    }

    @Override
    public void speichern(Schaetzanforderung schaetzanforderung) {
        springDataRepository.save(SchaetzanforderungJpaMapper.toEntity(schaetzanforderung));
    }

    @Override
    public Optional<Schaetzanforderung> findeMitId(SchaetzanforderungId id) {
        return springDataRepository.findById(id.wert())
                .map(SchaetzanforderungJpaMapper::toDomain);
    }

    @Override
    public List<Schaetzanforderung> findeAlleFuerProjekt(ProjektId projektId) {
        return springDataRepository.findByProjektId(projektId.wert()).stream()
                .map(SchaetzanforderungJpaMapper::toDomain)
                .toList();
    }

    @Override
    public void loeschen(SchaetzanforderungId id) {
        springDataRepository.deleteById(id.wert());
    }

    @Override
    @Transactional
    public void loescheAlleFuerProjekt(ProjektId projektId) {
        // Erst alle zugehörigen Schätzdurchführungen löschen
        List<SchaetzanforderungJpaEntity> anforderungen =
                springDataRepository.findByProjektId(projektId.wert());
        for (SchaetzanforderungJpaEntity sa : anforderungen) {
            springDataDurchfuehrungRepository.deleteBySchaetzanforderungId(sa.getId());
        }
        // Dann die Schätzanforderungen selbst löschen
        springDataRepository.deleteByProjektId(projektId.wert());
    }

    @Override
    public Optional<Schaetzanforderung> findeMitAnforderungsgruppeId(AnforderungsgruppeId id) {
        return springDataRepository.findAll().stream()
                .filter(entity -> entity.getGruppen().stream()
                        .anyMatch(g -> g.getId().equals(id.wert())))
                .findFirst()
                .map(SchaetzanforderungJpaMapper::toDomain);
    }

    @Override
    public Optional<Schaetzanforderung> findeMitAnforderungId(AnforderungId id) {
        return springDataRepository.findAll().stream()
                .filter(entity -> entity.getGruppen().stream()
                        .flatMap(g -> g.getAnforderungen().stream())
                        .anyMatch(a -> a.getId().equals(id.wert())))
                .findFirst()
                .map(SchaetzanforderungJpaMapper::toDomain);
    }
}
