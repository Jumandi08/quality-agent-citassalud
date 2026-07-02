package org.ups.citassaludservice.infrastructure.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.ups.citassaludservice.application.port.out.NotificacionWhatsAppPort;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.Paciente;
import org.ups.citassaludservice.domain.exception.NotificacionWhatsAppException;

@Component
public class WhatsAppNotificationStub implements NotificacionWhatsAppPort {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppNotificationStub.class);

    @Override
    public void enviarConfirmacion(Cita cita, Paciente paciente, Medico medico, FranjaHoraria franja) {
        if (paciente.getTelefonoWa() == null || paciente.getTelefonoWa().isBlank()) {
            throw new NotificacionWhatsAppException(
                    "Número de WhatsApp inválido para paciente " + paciente.getId(), null);
        }

        String mensaje = construirMensaje(cita, medico, franja);
        log.info("[WhatsApp STUB] Confirmación enviada a {} ({}): {}",
                paciente.getNombre(), paciente.getTelefonoWa(), mensaje);
    }

    public String construirMensaje(Cita cita, Medico medico, FranjaHoraria franja) {
        return "Cita confirmada #%s con Dr(a). %s (%s) el %s de %s a %s en %s"
                .formatted(cita.getId(), medico.getNombre(), medico.getEspecialidad(),
                        franja.getFecha(), franja.getHoraInicio(), franja.getHoraFin(),
                        medico.getConsultorio());
    }
}
