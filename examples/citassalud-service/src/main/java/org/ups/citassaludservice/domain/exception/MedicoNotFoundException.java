package org.ups.citassaludservice.domain.exception;

import java.util.UUID;

public class MedicoNotFoundException extends RuntimeException {

    private final UUID medicoId;

    public MedicoNotFoundException(UUID medicoId) {
        super("Médico no encontrado: " + medicoId);
        this.medicoId = medicoId;
    }

    public UUID getMedicoId() { return medicoId; }
}
