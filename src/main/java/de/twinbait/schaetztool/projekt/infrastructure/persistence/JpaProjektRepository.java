package de.twinbait.schaetztool.projekt.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.projekt.application.port.out.ProjektPersistenzPort;
import de.twinbait.schaetztool.projekt.domain.model.Projekt;
import de.twinbait.schaetztool.projekt.domain.model.ProjektId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaProjektRepository implements ProjektPersistenzPort {

    private final SpringDataProjektRepository springDataRepository;

    public JpaProjektRepository(SpringDataProjektRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void speichern(Projekt projekt) {
        springDataRepository.save(ProjektJpaMapper.toEntity(projekt));
    }

    @Override
    public Optional<Projekt> findeMitId(ProjektId id) {
        return springDataRepository.findById(id.wert())
                .map(ProjektJpaMapper::toDomain);
    }

    @Override
    public List<Projekt> findeAlleFuerProjektmanager(BenutzerId projektmanagerId) {
        return springDataRepository.findByProjektmanagerId(projektmanagerId.wert())
                .stream()
                .map(ProjektJpaMapper::toDomain)
                .toList();
    }

    @Override
    public void loeschen(ProjektId id) {
        springDataRepository.deleteById(id.wert());
    }
}
