package de.twinbait.schaetztool.identitaet.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataBenutzerRepository extends JpaRepository<BenutzerJpaEntity, UUID> {

    Optional<BenutzerJpaEntity> findByEmail(String email);
}
