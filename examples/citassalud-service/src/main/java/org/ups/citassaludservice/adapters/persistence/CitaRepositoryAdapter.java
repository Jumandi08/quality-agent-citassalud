package org.ups.citassaludservice.adapters.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citassaludservice.adapters.persistence.entity.CitaEntity;
import org.ups.citassaludservice.application.port.out.CitaRepository;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.EstadoCita;

import java.util.UUID;

@Repository
public class CitaRepositoryAdapter implements CitaRepository {

    private final CitaJpaRepository jpa;

    public CitaRepositoryAdapter(CitaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Cita save(Cita cita) {
        var entity = toEntity(cita);
        var saved = jpa.save(entity);
        return toDomain(saved);
    }

    private CitaEntity toEntity(Cita c) {
        var e = new CitaEntity();
        e.setId(c.getId() != null ? c.getId() : UUID.randomUUID());
        e.setPacienteId(c.getPacienteId());
        e.setMedicoId(c.getMedicoId());
        e.setFranjaId(c.getFranjaId());
        e.setEstado(CitaEntity.EstadoCitaJpa.valueOf(c.getEstado().name()));
        e.setFechaCreacion(c.getFechaCreacion());
        return e;
    }

    private Cita toDomain(CitaEntity e) {
        return new Cita(e.getId(), e.getPacienteId(), e.getMedicoId(), e.getFranjaId(),
                EstadoCita.valueOf(e.getEstado().name()), e.getFechaCreacion());
    }
}
