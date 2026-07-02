package org.ups.citassaludservice.adapters.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citassaludservice.adapters.persistence.entity.FranjaHorariaEntity;
import org.ups.citassaludservice.adapters.persistence.entity.MedicoEntity;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FranjaHorariaRepositoryAdapter implements FranjaHorariaRepository {

    private final FranjaHorariaJpaRepository jpa;
    private final MedicoJpaRepository medicoJpa;

    public FranjaHorariaRepositoryAdapter(FranjaHorariaJpaRepository jpa,
                                          MedicoJpaRepository medicoJpa) {
        this.jpa = jpa;
        this.medicoJpa = medicoJpa;
    }

    @Override
    public Optional<FranjaHoraria> findById(UUID id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public List<FranjaHoraria> findByMedicoIdAndFecha(UUID medicoId, LocalDate fecha) {
        return jpa.findByMedicoIdAndFecha(medicoId, fecha)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public FranjaHoraria save(FranjaHoraria franja) {
        var existing = jpa.findById(franja.getId())
                .orElseThrow(() -> new IllegalStateException("FranjaHoraria not found: " + franja.getId()));
        existing.setDisponible(franja.isDisponible());
        var saved = jpa.saveAndFlush(existing);
        return toDomain(saved);
    }

    private FranjaHoraria toDomain(FranjaHorariaEntity e) {
        return new FranjaHoraria(e.getId(), e.getMedico().getId(), e.getFecha(),
                e.getHoraInicio(), e.getHoraFin(), e.isDisponible(), e.getVersion());
    }
}
