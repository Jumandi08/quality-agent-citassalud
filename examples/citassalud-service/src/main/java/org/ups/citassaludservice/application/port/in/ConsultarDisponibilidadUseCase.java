package org.ups.citassaludservice.application.port.in;

import org.ups.citassaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ConsultarDisponibilidadUseCase {

    List<FranjaHoraria> consultar(UUID medicoId, LocalDate fecha);
}
