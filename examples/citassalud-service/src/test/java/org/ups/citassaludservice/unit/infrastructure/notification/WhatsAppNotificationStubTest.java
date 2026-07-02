package org.ups.citassaludservice.unit.infrastructure.notification;

import org.junit.jupiter.api.Test;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.EstadoCita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.Paciente;
import org.ups.citassaludservice.domain.exception.NotificacionWhatsAppException;
import org.ups.citassaludservice.infrastructure.notification.WhatsAppNotificationStub;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">FR-005</a>
 */
class WhatsAppNotificationStubTest {

    private final WhatsAppNotificationStub stub = new WhatsAppNotificationStub();

    private final UUID pacienteId = UUID.randomUUID();
    private final UUID medicoId = UUID.randomUUID();
    private final UUID franjaId = UUID.randomUUID();
    private final Medico medico = new Medico(medicoId, "Dr. Pérez", "Cardiología", "Consultorio 5");
    private final FranjaHoraria franja = new FranjaHoraria(franjaId, medicoId,
            LocalDate.of(2026, 7, 15), LocalTime.of(9, 0), LocalTime.of(9, 30), false, 0L);
    private final Cita cita = new Cita(UUID.randomUUID(), pacienteId, medicoId, franjaId,
            EstadoCita.CONFIRMADA, LocalDateTime.now());

    @Test
    void should_include_especialidad_fecha_hora_y_consultorio_in_mensaje() {
        String mensaje = stub.construirMensaje(cita, medico, franja);

        assertThat(mensaje)
                .contains(medico.getEspecialidad())
                .contains(medico.getConsultorio())
                .contains(franja.getFecha().toString())
                .contains(franja.getHoraInicio().toString())
                .contains(franja.getHoraFin().toString());
    }

    @Test
    void should_throw_NotificacionWhatsAppException_when_telefono_is_blank() {
        var paciente = new Paciente(pacienteId, "Ana García", "");

        assertThatThrownBy(() -> stub.enviarConfirmacion(cita, paciente, medico, franja))
                .isInstanceOf(NotificacionWhatsAppException.class);
    }
}
