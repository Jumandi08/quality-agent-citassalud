package org.ups.citassaludservice.adapters.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citassaludservice.adapters.persistence.entity.PacienteEntity;
import org.ups.citassaludservice.application.port.out.PacienteRepository;
import org.ups.citassaludservice.domain.Paciente;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PacienteRepositoryAdapter implements PacienteRepository {

    private final PacienteJpaRepository jpa;

    public PacienteRepositoryAdapter(PacienteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Paciente> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private Paciente toDomain(PacienteEntity e) {
        return new Paciente(e.getId(), e.getNombre(), e.getTelefonoWa());
    }
}
