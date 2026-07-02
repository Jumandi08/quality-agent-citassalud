package org.ups.citassaludservice.unit.domain;

import org.junit.jupiter.api.Test;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.exception.MedicoNotFoundException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
class MedicoTest {

    @Test
    void should_hold_all_fields_when_created() {
        var id = UUID.randomUUID();
        var medico = new Medico(id, "Dr. Pérez", "Cardiología", "Consultorio 5");

        assertThat(medico.getId()).isEqualTo(id);
        assertThat(medico.getNombre()).isEqualTo("Dr. Pérez");
        assertThat(medico.getEspecialidad()).isEqualTo("Cardiología");
        assertThat(medico.getConsultorio()).isEqualTo("Consultorio 5");
    }

    @Test
    void should_throw_MedicoNotFoundException_when_medico_not_found() {
        var medicoId = UUID.randomUUID();

        var exception = new MedicoNotFoundException(medicoId);

        assertThat(exception.getMedicoId()).isEqualTo(medicoId);
        assertThat(exception.getMessage()).contains(medicoId.toString());
    }
}
