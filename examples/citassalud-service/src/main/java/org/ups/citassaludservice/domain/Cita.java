package org.ups.citassaludservice.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Cita {

    private final UUID id;
    private final UUID pacienteId;
    private final UUID medicoId;
    private final UUID franjaId;
    private final EstadoCita estado;
    private final LocalDateTime fechaCreacion;

    public Cita(UUID id, UUID pacienteId, UUID medicoId, UUID franjaId,
                EstadoCita estado, LocalDateTime fechaCreacion) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.medicoId = medicoId;
        this.franjaId = franjaId;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public UUID getId() { return id; }
    public UUID getPacienteId() { return pacienteId; }
    public UUID getMedicoId() { return medicoId; }
    public UUID getFranjaId() { return franjaId; }
    public EstadoCita getEstado() { return estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
