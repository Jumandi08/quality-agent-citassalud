package org.ups.citassaludservice.unit.domain;

import org.junit.jupiter.api.Test;
import org.ups.citassaludservice.domain.FranjaHoraria;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
class FranjaHorariaTest {

    @Test
    void should_be_available_when_created() {
        var franja = new FranjaHoraria(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2026, 7, 15),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L);

        assertThat(franja.isDisponible()).isTrue();
    }

    @Test
    void should_mark_unavailable_when_booked() {
        var franja = new FranjaHoraria(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2026, 7, 15),
                LocalTime.of(9, 0), LocalTime.of(9, 30),
                true, 0L);

        franja.marcarOcupada();

        assertThat(franja.isDisponible()).isFalse();
    }
}
