package de.twinbait.schaetztool.projekt.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataProjektRepository extends JpaRepository<ProjektJpaEntity, UUID> {

    List<ProjektJpaEntity> findByProjektmanagerId(UUID projektmanagerId);
}
