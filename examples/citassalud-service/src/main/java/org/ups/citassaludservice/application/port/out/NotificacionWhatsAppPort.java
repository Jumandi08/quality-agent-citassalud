package org.ups.citassaludservice.application.port.out;

import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.Paciente;

public interface NotificacionWhatsAppPort {

    /**
     * @throws NotificacionWhatsAppException si el envío falla o el número es inválido;
     *         el llamador NO debe revertir la reserva ya confirmada por este fallo.
     */
    void enviarConfirmacion(Cita cita, Paciente paciente, Medico medico, FranjaHoraria franja);
}
