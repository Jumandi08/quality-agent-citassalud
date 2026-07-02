package org.ups.citassaludservice.application.port.out;

import org.ups.citassaludservice.domain.Paciente;

import java.util.Optional;
import java.util.UUID;

public interface PacienteRepository {

    Optional<Paciente> findById(UUID id);
}
