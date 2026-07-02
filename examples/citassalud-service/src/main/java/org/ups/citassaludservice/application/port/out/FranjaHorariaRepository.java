package org.ups.citassaludservice.application.port.out;

import org.ups.citassaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FranjaHorariaRepository {

    Optional<FranjaHoraria> findById(UUID id);

    List<FranjaHoraria> findByMedicoIdAndFecha(UUID medicoId, LocalDate fecha);

    FranjaHoraria save(FranjaHoraria franja);
}
