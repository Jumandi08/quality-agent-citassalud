package org.ups.citassaludservice.unit.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citassaludservice.application.port.out.CitaRepository;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.application.port.out.NotificacionWhatsAppPort;
import org.ups.citassaludservice.application.port.out.PacienteRepository;
import org.ups.citassaludservice.application.usecase.ReservarCitaService;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.EstadoCita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.Paciente;
import org.ups.citassaludservice.domain.exception.FranjaNoDisponibleException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@ExtendWith(MockitoExtension.class)
class ReservarCitaServiceTest {

    @Mock private FranjaHorariaRepository franjaHorariaRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private PacienteRepository pacienteRepository;
    @Mock private MedicoRepository medicoRepository;
    @Mock private NotificacionWhatsAppPort notificacionWhatsAppPort;

    @InjectMocks
    private ReservarCitaService service;

    private UUID pacienteId;
    private UUID franjaId;
    private UUID medicoId;
    private Paciente paciente;
    private Medico medico;
    private FranjaHoraria franja;

    @BeforeEach
    void setUp() {
        pacienteId = UUID.randomUUID();
        franjaId = UUID.randomUUID();
        medicoId = UUID.randomUUID();
        paciente = new Paciente(pacienteId, "Ana García", "+593987654321");
        medico = new Medico(medicoId, "Dr. Pérez", "Medicina General", "Consultorio 3");
        franja = new FranjaHoraria(franjaId, medicoId, LocalDate.of(2026, 7, 15),
                LocalTime.of(9, 0), LocalTime.of(9, 30), true, 0L);
    }

    @Test
    void should_create_cita_when_franja_available() {
        var cita = new Cita(UUID.randomUUID(), pacienteId, medicoId, franjaId,
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.save(any())).thenReturn(franja);
        when(citaRepository.save(any())).thenReturn(cita);

        var result = service.reservar(pacienteId, franjaId);

        assertThat(result).isNotNull();
        assertThat(result.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
    }

    @Test
    void should_send_whatsapp_notification_when_cita_created() {
        var cita = new Cita(UUID.randomUUID(), pacienteId, medicoId, franjaId,
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.save(any())).thenReturn(franja);
        when(citaRepository.save(any())).thenReturn(cita);

        service.reservar(pacienteId, franjaId);

        verify(notificacionWhatsAppPort).enviarConfirmacion(any(Cita.class), eq(paciente), eq(medico), eq(franja));
    }

    @Test
    void should_confirm_reserva_when_whatsapp_telefono_invalido() {
        var cita = new Cita(UUID.randomUUID(), pacienteId, medicoId, franjaId,
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.save(any())).thenReturn(franja);
        when(citaRepository.save(any())).thenReturn(cita);
        doThrow(new org.ups.citassaludservice.domain.exception.NotificacionWhatsAppException("número inválido", null))
                .when(notificacionWhatsAppPort).enviarConfirmacion(any(), any(), any(), any());

        var result = service.reservar(pacienteId, franjaId);

        assertThat(result).isNotNull();
        assertThat(result.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
    }

    @Test
    void should_confirm_reserva_when_whatsapp_servicio_no_disponible() {
        var cita = new Cita(UUID.randomUUID(), pacienteId, medicoId, franjaId,
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.save(any())).thenReturn(franja);
        when(citaRepository.save(any())).thenReturn(cita);
        doThrow(new org.ups.citassaludservice.domain.exception.NotificacionWhatsAppException(
                "servicio de mensajería no disponible", new java.net.SocketTimeoutException("timeout")))
                .when(notificacionWhatsAppPort).enviarConfirmacion(any(), any(), any(), any());

        var result = service.reservar(pacienteId, franjaId);

        assertThat(result).isNotNull();
        assertThat(result.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
    }

    @Test
    void should_throw_FranjaNoDisponibleException_when_franja_unavailable() {
        var franjaOcupada = new FranjaHoraria(franjaId, medicoId, LocalDate.of(2026, 7, 15),
                LocalTime.of(9, 0), LocalTime.of(9, 30), false, 0L);
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franjaOcupada));
        when(franjaHorariaRepository.findByMedicoIdAndFecha(eq(medicoId), any()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void should_treat_optimistic_lock_exception_as_unavailable() {
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(franjaHorariaRepository.save(any()))
                .thenThrow(new org.springframework.dao.OptimisticLockingFailureException("conflict"));
        when(franjaHorariaRepository.findByMedicoIdAndFecha(eq(medicoId), any()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void should_treat_data_integrity_violation_on_cita_save_as_unavailable() {
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franja));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.save(any())).thenReturn(franja);
        when(citaRepository.save(any()))
                .thenThrow(new org.springframework.dao.DataIntegrityViolationException("uq_cita_franja"));
        when(franjaHorariaRepository.findByMedicoIdAndFecha(eq(medicoId), any()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class);
    }

    @Test
    void should_include_alternatives_when_franja_unavailable() {
        var franjaOcupada = new FranjaHoraria(franjaId, medicoId, LocalDate.of(2026, 7, 15),
                LocalTime.of(9, 0), LocalTime.of(9, 30), false, 0L);
        var alt1 = new FranjaHoraria(UUID.randomUUID(), medicoId, LocalDate.of(2026, 7, 15),
                LocalTime.of(10, 0), LocalTime.of(10, 30), true, 0L);
        var alt2 = new FranjaHoraria(UUID.randomUUID(), medicoId, LocalDate.of(2026, 7, 15),
                LocalTime.of(11, 0), LocalTime.of(11, 30), true, 0L);
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(franjaHorariaRepository.findById(franjaId)).thenReturn(Optional.of(franjaOcupada));
        when(franjaHorariaRepository.findByMedicoIdAndFecha(eq(medicoId), any()))
                .thenReturn(List.of(alt1, alt2));

        assertThatThrownBy(() -> service.reservar(pacienteId, franjaId))
                .isInstanceOf(FranjaNoDisponibleException.class)
                .satisfies(ex -> {
                    var e = (FranjaNoDisponibleException) ex;
                    assertThat(e.getAlternativas()).hasSize(2);
                });
    }
}
