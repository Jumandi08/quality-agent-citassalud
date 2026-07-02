package org.ups.citassaludservice.domain;

import java.util.UUID;

public class Paciente {

    private final UUID id;
    private final String nombre;
    private final String telefonoWa;

    public Paciente(UUID id, String nombre, String telefonoWa) {
        this.id = id;
        this.nombre = nombre;
        this.telefonoWa = telefonoWa;
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefonoWa() { return telefonoWa; }
}
