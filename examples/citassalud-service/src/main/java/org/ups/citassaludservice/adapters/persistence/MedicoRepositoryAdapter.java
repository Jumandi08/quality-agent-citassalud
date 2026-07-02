package org.ups.citassaludservice.adapters.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citassaludservice.adapters.persistence.entity.MedicoEntity;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.domain.Medico;

import java.util.Optional;
import java.util.UUID;

@Repository
public class MedicoRepositoryAdapter implements MedicoRepository {

    private final MedicoJpaRepository jpa;

    public MedicoRepositoryAdapter(MedicoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Medico> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    private Medico toDomain(MedicoEntity e) {
        return new Medico(e.getId(), e.getNombre(), e.getEspecialidad(), e.getConsultorio());
    }
}
