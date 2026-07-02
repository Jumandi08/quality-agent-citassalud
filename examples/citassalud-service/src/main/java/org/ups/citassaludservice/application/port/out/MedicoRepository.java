package org.ups.citassaludservice.application.port.out;

import org.ups.citassaludservice.domain.Medico;

import java.util.Optional;
import java.util.UUID;

public interface MedicoRepository {

    Optional<Medico> findById(UUID id);
}
