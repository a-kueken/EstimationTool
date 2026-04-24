package de.twinbait.schaetztool.identitaet.infrastructure.persistence;

import de.twinbait.schaetztool.identitaet.application.port.out.BenutzerPersistenzPort;
import de.twinbait.schaetztool.identitaet.domain.model.Benutzer;
import de.twinbait.schaetztool.identitaet.domain.model.BenutzerId;
import de.twinbait.schaetztool.schaetzanforderung.domain.model.EmailAdresse;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaBenutzerRepository implements BenutzerPersistenzPort {

    private final SpringDataBenutzerRepository springDataRepository;

    public JpaBenutzerRepository(SpringDataBenutzerRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public void speichern(Benutzer benutzer) {
        springDataRepository.save(BenutzerJpaMapper.toEntity(benutzer));
    }

    @Override
    public Optional<Benutzer> findeMitId(BenutzerId id) {
        return springDataRepository.findById(id.wert())
                .map(BenutzerJpaMapper::toDomain);
    }

    @Override
    public Optional<Benutzer> findeMitEmail(EmailAdresse email) {
        return springDataRepository.findByEmail(email.wert())
                .map(BenutzerJpaMapper::toDomain);
    }
}
