package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataSchaetzdurchfuehrungRepository extends JpaRepository<SchaetzdurchfuehrungJpaEntity, UUID> {

    Optional<SchaetzdurchfuehrungJpaEntity> findByInviteToken(String token);

    List<SchaetzdurchfuehrungJpaEntity> findBySchaetzanforderungId(UUID schaetzanforderungId);

    @Modifying
    @Transactional
    void deleteBySchaetzanforderungId(UUID schaetzanforderungId);
}
