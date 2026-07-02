package org.ups.citassaludservice.domain;

import java.util.UUID;

public class Medico {

    private final UUID id;
    private final String nombre;
    private final String especialidad;
    private final String consultorio;

    public Medico(UUID id, String nombre, String especialidad, String consultorio) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.consultorio = consultorio;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEspecialidad() { return especialidad; }
    public String getConsultorio() { return consultorio; }
}
