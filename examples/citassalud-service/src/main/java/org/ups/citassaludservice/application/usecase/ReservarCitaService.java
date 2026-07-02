package org.ups.citassaludservice.application.usecase;

import org.ups.citassaludservice.application.port.in.ReservarCitaUseCase;
import org.ups.citassaludservice.application.port.out.CitaRepository;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.application.port.out.NotificacionWhatsAppPort;
import org.ups.citassaludservice.application.port.out.PacienteRepository;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.EstadoCita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.exception.FranjaNoDisponibleException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ReservarCitaService implements ReservarCitaUseCase {

    private final PacienteRepository pacienteRepository;
    private final FranjaHorariaRepository franjaHorariaRepository;
    private final MedicoRepository medicoRepository;
    private final CitaRepository citaRepository;
    private final NotificacionWhatsAppPort notificacion;

    public ReservarCitaService(PacienteRepository pacienteRepository,
                               FranjaHorariaRepository franjaHorariaRepository,
                               MedicoRepository medicoRepository,
                               CitaRepository citaRepository,
                               NotificacionWhatsAppPort notificacion) {
        this.pacienteRepository = pacienteRepository;
        this.franjaHorariaRepository = franjaHorariaRepository;
        this.medicoRepository = medicoRepository;
        this.citaRepository = citaRepository;
        this.notificacion = notificacion;
    }

    @Override
    public Cita reservar(UUID pacienteId, UUID franjaId) {
        var paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado: " + pacienteId));

        var franja = franjaHorariaRepository.findById(franjaId)
                .orElseThrow(() -> new IllegalArgumentException("Franja no encontrada: " + franjaId));

        if (!franja.isDisponible()) {
            var alternativas = getAlternativas(franja);
            throw new FranjaNoDisponibleException(franjaId, alternativas);
        }

        try {
            franja.marcarOcupada();
            franjaHorariaRepository.save(franja);
        } catch (OptimisticLockingFailureException e) {
            var alternativas = getAlternativas(franja);
            throw new FranjaNoDisponibleException(franjaId, alternativas);
        }

        var medico = medicoRepository.findById(franja.getMedicoId())
                .orElseThrow(() -> new IllegalStateException("Medico no encontrado: " + franja.getMedicoId()));

        var cita = new Cita(UUID.randomUUID(), pacienteId, franja.getMedicoId(), franjaId,
                EstadoCita.CONFIRMADA, LocalDateTime.now());
        Cita citaGuardada;
        try {
            citaGuardada = citaRepository.save(cita);
        } catch (DataIntegrityViolationException e) {
            var alternativas = getAlternativas(franja);
            throw new FranjaNoDisponibleException(franjaId, alternativas);
        }

        try {
            notificacion.enviarConfirmacion(citaGuardada, paciente, medico, franja);
        } catch (RuntimeException e) {
            // La reserva ya está confirmada y persistida; un fallo de notificación
            // (número inválido, servicio caído) no debe revertirla ni propagarse al paciente.
        }

        return citaGuardada;
    }

    private List<FranjaHoraria> getAlternativas(FranjaHoraria franja) {
        return franjaHorariaRepository
                .findByMedicoIdAndFecha(franja.getMedicoId(), franja.getFecha())
                .stream()
                .filter(FranjaHoraria::isDisponible)
                .toList();
    }
}
