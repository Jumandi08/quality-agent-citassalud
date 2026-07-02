package org.ups.citassaludservice.application.port.out;

import org.ups.citassaludservice.domain.Cita;

public interface CitaRepository {

    Cita save(Cita cita);
}
