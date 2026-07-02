package org.ups.citassaludservice.application.port.in;

import org.ups.citassaludservice.domain.Cita;

import java.util.UUID;

public interface ReservarCitaUseCase {

    Cita reservar(UUID pacienteId, UUID franjaId);
}
