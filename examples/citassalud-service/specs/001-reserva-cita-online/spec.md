# Feature Specification: Reserva de Cita en Línea 24/7

**Feature Branch**: `001-reserva-cita-online`

**Created**: 2026-06-27

**Status**: Draft

**Epic**: E-01 | **Story**: US-01 | **Story Points**: 8

**Input**: Como paciente, quiero reservar una cita en línea en cualquier momento del día, para no
tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Reserva exitosa de cita disponible (Priority: P1)

Un paciente accede al sistema en cualquier momento del día (incluyendo fuera del horario de
atención telefónica), elige un médico, selecciona una fecha y franja horaria disponibles, y
confirma la reserva. El sistema registra la cita y notifica al paciente por WhatsApp.

**Why this priority**: Es el flujo principal que entrega el valor central de la funcionalidad.
Sin él no hay reserva online; todos los demás escenarios dependen de que este flujo funcione.

**Independent Test**: Puede probarse de forma aislada ejecutando el flujo completo de reserva
con datos válidos y verificando que la cita quede persistida y se envíe la notificación por
WhatsApp (o su simulación en pruebas).

**Acceptance Scenarios**:

1. **Dado** que el paciente accede al sistema fuera del horario de atención telefónica,
   **Cuando** elige un médico, una fecha y una franja horaria disponibles y confirma la reserva,
   **Entonces** la cita queda registrada en el sistema y el paciente recibe una confirmación
   por WhatsApp con los datos de la cita (médico, fecha, hora, lugar).

2. **Dado** que el paciente ha completado todos los campos requeridos (médico, fecha, hora),
   **Cuando** confirma la reserva,
   **Entonces** el sistema genera un identificador único de cita y lo incluye en la
   notificación de confirmación enviada al paciente.

3. **Dado** que el paciente accede al sistema a las 3:00 AM (fuera de horario de oficina),
   **Cuando** realiza una reserva válida,
   **Entonces** la reserva se procesa de forma inmediata sin restricción horaria.

---

### User Story 2 - Intento de reserva en franja no disponible (Priority: P2)

Un paciente intenta seleccionar una franja horaria que ya está ocupada. El sistema le informa
que la franja no está disponible y lo guía para elegir otra alternativa.

**Why this priority**: Protege la integridad de los datos evitando doble reserva en el mismo
slot y ofrece retroalimentación útil al usuario, pero solo aplica después de que el flujo
principal (P1) esté funcionando.

**Independent Test**: Puede probarse de forma aislada creando una cita previa en un slot y
verificando que un segundo intento de reserva en ese mismo slot sea rechazado con el mensaje
apropiado.

**Acceptance Scenarios**:

1. **Dado** que una franja horaria de un médico ya está reservada por otro paciente,
   **Cuando** el paciente actual intenta confirmar esa misma franja,
   **Entonces** el sistema muestra la franja como "no disponible" y presenta al paciente
   las franjas alternativas disponibles para ese médico en el mismo día o días siguientes.

2. **Dado** que el paciente está visualizando el calendario de disponibilidad,
   **Cuando** consulta las franjas horarias,
   **Entonces** las franjas ya ocupadas aparecen visualmente diferenciadas (no seleccionables)
   para evitar que el paciente intente reservar una franja bloqueada.

---

### Edge Cases

- ¿Qué ocurre si el médico cancela su disponibilidad después de que el paciente ya inició el
  proceso de reserva pero antes de confirmarlo?
- ¿Cómo maneja el sistema dos pacientes que intentan reservar la misma franja de forma
  simultánea (condición de carrera)?
- ¿Qué sucede si el número de WhatsApp del paciente es inválido o el servicio de mensajería
  no está disponible al momento de enviar la confirmación?
- ¿Puede el paciente reservar múltiples citas con el mismo médico en el mismo día? **Resuelto:**
  sí, el sistema lo permite; no existe restricción de negocio que limite el número de citas de
  un paciente con un médico en una misma fecha, siempre que cada una ocupe una franja horaria
  distinta y disponible (ver FR-008, integridad de agenda por franja).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE permitir a un paciente autenticado consultar la disponibilidad
  de franjas horarias de cualquier médico registrado en cualquier momento del día, los 7 días
  de la semana.
- **FR-002**: El sistema DEBE permitir al paciente seleccionar un médico, una fecha y una
  franja horaria disponible para crear una reserva de cita.
- **FR-003**: El sistema DEBE registrar la cita con un identificador único, asociando: paciente,
  médico, fecha, hora de inicio y hora de fin.
- **FR-004**: El sistema DEBE marcar la franja horaria como ocupada inmediatamente después de
  confirmar la reserva, impidiendo que otro paciente la seleccione.
- **FR-005**: El sistema DEBE enviar una notificación de confirmación al paciente por WhatsApp
  con los datos completos de la cita (médico, especialidad, fecha, hora, lugar o modalidad).
- **FR-006**: El sistema DEBE mostrar las franjas ya ocupadas como no seleccionables al momento
  de consultar disponibilidad.
- **FR-007**: Cuando el paciente intenta confirmar una franja ocupada (p. ej., por condición de
  carrera), el sistema DEBE rechazar la reserva, informar al paciente y presentar alternativas
  disponibles.
- **FR-008**: El sistema DEBE garantizar que no se generen dos reservas activas para el mismo
  médico en la misma franja horaria (integridad de agenda).

### Key Entities

- **Paciente**: Persona que solicita la cita; identificado en el sistema con número de contacto
  WhatsApp para notificaciones.
- **Médico**: Profesional de salud con nombre, especialidad y agenda de disponibilidad.
- **FranjaHoraria**: Bloque de tiempo (fecha, hora inicio, hora fin) asociado a un médico;
  puede estar disponible u ocupado.
- **Cita**: Reserva confirmada que vincula un Paciente con un Médico en una FranjaHoraria;
  tiene un identificador único y estado (confirmada, cancelada).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Un paciente puede completar el proceso de reserva de una cita (desde seleccionar
  médico hasta recibir confirmación) en menos de 3 minutos.
- **SC-002**: El 95% de los intentos de reserva con datos válidos se completan exitosamente
  sin errores del sistema.
- **SC-003**: La notificación de confirmación por WhatsApp es recibida por el paciente en menos
  de 30 segundos después de confirmar la reserva.
- **SC-004**: El sistema garantiza disponibilidad para reservas las 24 horas del día, los 7
  días de la semana, con un tiempo de inactividad programado menor al 1% mensual.
- **SC-005**: Cero reservas duplicadas en la misma franja horaria para el mismo médico (tasa
  de conflicto = 0%).
- **SC-006**: El 90% de los pacientes que intentan reservar una franja no disponible logran
  encontrar y reservar una alternativa en la misma sesión.

## Assumptions

- Los pacientes ya están registrados en el sistema con un número de WhatsApp válido verificado;
  el registro de pacientes está fuera del alcance de esta historia.
- Los médicos y sus agendas de disponibilidad (franjas horarias) ya existen en el sistema;
  la gestión de agendas médicas está fuera del alcance de esta historia.
- La integración con WhatsApp Business API está disponible como servicio existente en la
  plataforma; esta historia solo consume dicho servicio.
- La autenticación del paciente (login) ya existe en el sistema; esta historia asume que el
  paciente está autenticado antes de iniciar la reserva.
- Una franja horaria tiene una duración fija predefinida por la especialidad médica (p. ej.,
  30 minutos); la configuración de duración está fuera del alcance.
- El alcance de notificación se limita a WhatsApp; correo electrónico u otros canales son
  fuera del alcance para esta iteración.
- El sistema opera bajo una zona horaria única configurada a nivel de plataforma.
