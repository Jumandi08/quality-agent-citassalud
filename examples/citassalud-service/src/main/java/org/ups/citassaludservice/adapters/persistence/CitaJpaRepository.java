package org.ups.citassaludservice.adapters.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.citassaludservice.adapters.persistence.entity.CitaEntity;

import java.util.UUID;

public interface CitaJpaRepository extends JpaRepository<CitaEntity, UUID> {
}
