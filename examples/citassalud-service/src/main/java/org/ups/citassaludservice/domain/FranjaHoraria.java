package org.ups.citassaludservice.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class FranjaHoraria {

    private final UUID id;
    private final UUID medicoId;
    private final LocalDate fecha;
    private final LocalTime horaInicio;
    private final LocalTime horaFin;
    private boolean disponible;
    private final Long version;

    public FranjaHoraria(UUID id, UUID medicoId, LocalDate fecha, LocalTime horaInicio,
                         LocalTime horaFin, boolean disponible, Long version) {
        this.id = id;
        this.medicoId = medicoId;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.disponible = disponible;
        this.version = version;
    }

    public void marcarOcupada() {
        this.disponible = false;
    }

    public UUID getId() { return id; }
    public UUID getMedicoId() { return medicoId; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public boolean isDisponible() { return disponible; }
    public Long getVersion() { return version; }
}
