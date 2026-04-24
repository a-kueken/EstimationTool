package de.twinbait.schaetztool.schaetzanforderung.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface SpringDataSchaetzanforderungRepository extends JpaRepository<SchaetzanforderungJpaEntity, UUID> {

    List<SchaetzanforderungJpaEntity> findByProjektId(UUID projektId);

    @Modifying
    @Transactional
    void deleteByProjektId(UUID projektId);
}
