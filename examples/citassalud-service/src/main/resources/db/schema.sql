CREATE TABLE IF NOT EXISTS paciente (
    id          UUID        NOT NULL,
    nombre      VARCHAR(150) NOT NULL,
    telefono_wa VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT uq_paciente_telefono UNIQUE (telefono_wa)
);

CREATE TABLE IF NOT EXISTS medico (
    id           UUID         NOT NULL,
    nombre       VARCHAR(150) NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    consultorio  VARCHAR(100),
    CONSTRAINT pk_medico PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS franja_horaria (
    id          UUID    NOT NULL,
    medico_id   UUID    NOT NULL,
    fecha       DATE    NOT NULL,
    hora_inicio TIME    NOT NULL,
    hora_fin    TIME    NOT NULL,
    disponible  BOOLEAN NOT NULL DEFAULT TRUE,
    version     BIGINT  NOT NULL DEFAULT 0,
    CONSTRAINT pk_franja PRIMARY KEY (id),
    CONSTRAINT fk_franja_medico FOREIGN KEY (medico_id) REFERENCES medico(id),
    CONSTRAINT uq_franja_slot UNIQUE (medico_id, fecha, hora_inicio)
);

CREATE TABLE IF NOT EXISTS cita (
    id            UUID        NOT NULL,
    paciente_id   UUID        NOT NULL,
    medico_id     UUID        NOT NULL,
    franja_id     UUID        NOT NULL,
    estado        VARCHAR(20) NOT NULL,
    fecha_creacion TIMESTAMP  NOT NULL,
    CONSTRAINT pk_cita PRIMARY KEY (id),
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    CONSTRAINT fk_cita_medico   FOREIGN KEY (medico_id)   REFERENCES medico(id),
    CONSTRAINT fk_cita_franja   FOREIGN KEY (franja_id)   REFERENCES franja_horaria(id),
    CONSTRAINT uq_cita_franja   UNIQUE (franja_id)
);
