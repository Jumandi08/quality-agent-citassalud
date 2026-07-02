package org.ups.citassaludservice.domain.exception;

import org.ups.citassaludservice.domain.FranjaHoraria;

import java.util.List;
import java.util.UUID;

public class FranjaNoDisponibleException extends RuntimeException {

    private final UUID franjaId;
    private final List<FranjaHoraria> alternativas;

    public FranjaNoDisponibleException(UUID franjaId, List<FranjaHoraria> alternativas) {
        super("La franja " + franjaId + " ya no está disponible");
        this.franjaId = franjaId;
        this.alternativas = alternativas;
    }

    public UUID getFranjaId() { return franjaId; }
    public List<FranjaHoraria> getAlternativas() { return alternativas; }
}
