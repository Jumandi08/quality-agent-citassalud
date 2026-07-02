# Data Model: Reserva de Cita en Línea 24/7

**Feature**: US-01 | **Date**: 2026-06-27

## Entities

### Paciente

Representa al usuario del sistema que solicita una cita médica.

| Campo          | Tipo    | Restricciones                              | Descripción                              |
|----------------|---------|--------------------------------------------|------------------------------------------|
| id             | UUID    | PK, generado                               | Identificador único del paciente         |
| nombre         | String  | NOT NULL, max 150 chars                    | Nombre completo                          |
| telefonoWa     | String  | NOT NULL, unique, formato E.164            | Número WhatsApp para notificaciones      |

**Notas**: El registro de pacientes está fuera del alcance de US-01. Esta entidad existe previamente.

---

### Medico

Representa al profesional de salud con agenda de disponibilidad.

| Campo        | Tipo    | Restricciones               | Descripción                        |
|--------------|---------|-----------------------------|------------------------------------|
| id           | UUID    | PK, generado                | Identificador único del médico     |
| nombre       | String  | NOT NULL, max 150 chars     | Nombre completo                    |
| especialidad | String  | NOT NULL, max 100 chars     | Especialidad médica                |
| consultorio  | String  | max 100 chars               | Ubicación o enlace de telemedicina |

**Notas**: La gestión de médicos y agendas está fuera del alcance de US-01. Esta entidad existe previamente.

---

### FranjaHoraria

Bloque de tiempo disponible u ocupado en la agenda de un médico.

| Campo       | Tipo        | Restricciones                                     | Descripción                                    |
|-------------|-------------|---------------------------------------------------|------------------------------------------------|
| id          | UUID        | PK, generado                                      | Identificador único de la franja               |
| medicoId    | UUID        | FK → Medico.id, NOT NULL                          | Médico al que pertenece la franja              |
| fecha       | LocalDate   | NOT NULL                                          | Fecha de la franja                             |
| horaInicio  | LocalTime   | NOT NULL                                          | Hora de inicio de la franja                   |
| horaFin     | LocalTime   | NOT NULL, horaFin > horaInicio                    | Hora de fin de la franja                      |
| disponible  | boolean     | NOT NULL, default true                            | Indica si la franja puede reservarse           |
| version     | Long        | NOT NULL, Optimistic Locking (`@Version`)         | Control de concurrencia optimista              |

**Constraint único**: `(medico_id, fecha, hora_inicio)` — previene slots duplicados.

**Regla de negocio**: `disponible = false` cuando una `Cita` activa referencia esta franja.

---

### Cita

Reserva confirmada que vincula un Paciente, un Médico y una FranjaHoraria.

| Campo         | Tipo          | Restricciones                                  | Descripción                                |
|---------------|---------------|------------------------------------------------|--------------------------------------------|
| id            | UUID          | PK, generado                                   | Identificador único de la cita             |
| pacienteId    | UUID          | FK → Paciente.id, NOT NULL                     | Paciente que realizó la reserva            |
| medicoId      | UUID          | FK → Medico.id, NOT NULL                       | Médico asignado                            |
| franjaId      | UUID          | FK → FranjaHoraria.id, NOT NULL, unique        | Franja reservada (1 cita por franja)       |
| estado        | EstadoCita    | NOT NULL, default CONFIRMADA                   | Estado de la cita                          |
| fechaCreacion | LocalDateTime | NOT NULL, auto-generado                        | Marca temporal de la reserva               |

**Estado (enum EstadoCita)**: `CONFIRMADA`, `CANCELADA`.

**Constraint único**: `(franja_id)` — garantiza que cada franja solo tenga una cita activa.

## Relaciones

```
Paciente  1 ──── * Cita
Medico    1 ──── * FranjaHoraria
Medico    1 ──── * Cita
FranjaHoraria 1 ──── 0..1 Cita
```

## State Transitions

### FranjaHoraria.disponible

```
[true] ──── reserva confirmada ────► [false]
[false] ──── cita cancelada ────► [true]
```

### Cita.estado

```
[CONFIRMADA] ──── cancelación ────► [CANCELADA]
```

## Validation Rules

| Regla  | Descripción                                                                  |
|--------|------------------------------------------------------------------------------|
| VR-001 | `FranjaHoraria.disponible` DEBE ser `true` para poder crear una `Cita`.      |
| VR-002 | No puede existir más de una `Cita` con estado `CONFIRMADA` por `franjaId`.   |
| VR-003 | `horaFin` DEBE ser estrictamente mayor que `horaInicio`.                     |
| VR-004 | `fecha` de la franja DEBE ser igual o posterior a la fecha actual.            |
| VR-005 | `telefonoWa` DEBE cumplir formato E.164 (e.g., `+573001234567`).             |
