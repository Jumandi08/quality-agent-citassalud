package org.ups.citassaludservice.adapters.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.ups.citassaludservice.adapters.persistence.entity.PacienteEntity;

import java.util.UUID;

public interface PacienteJpaRepository extends JpaRepository<PacienteEntity, UUID> {
}
