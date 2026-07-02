package org.ups.citassaludservice.unit.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.application.usecase.ConsultarDisponibilidadService;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.Medico;
import org.ups.citassaludservice.domain.exception.MedicoNotFoundException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@ExtendWith(MockitoExtension.class)
class ConsultarDisponibilidadServiceTest {

    @Mock
    private FranjaHorariaRepository franjaHorariaRepository;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private ConsultarDisponibilidadService service;

    private UUID medicoId;
    private LocalDate fecha;
    private Medico medico;

    @BeforeEach
    void setUp() {
        medicoId = UUID.randomUUID();
        fecha = LocalDate.of(2026, 7, 15);
        medico = new Medico(medicoId, "Dr. Pérez", "Medicina General", "Consultorio 3");
    }

    @Test
    void should_return_franjas_when_medico_exists() {
        var franjas = List.of(
                new FranjaHoraria(UUID.randomUUID(), medicoId, fecha,
                        LocalTime.of(9, 0), LocalTime.of(9, 30), true, 0L),
                new FranjaHoraria(UUID.randomUUID(), medicoId, fecha,
                        LocalTime.of(9, 30), LocalTime.of(10, 0), false, 0L)
        );
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(franjaHorariaRepository.findByMedicoIdAndFecha(medicoId, fecha)).thenReturn(franjas);

        var result = service.consultar(medicoId, fecha);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).isDisponible()).isTrue();
        assertThat(result.get(1).isDisponible()).isFalse();
    }

    @Test
    void should_throw_MedicoNotFoundException_when_medico_not_found() {
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar(medicoId, fecha))
                .isInstanceOf(MedicoNotFoundException.class)
                .hasMessageContaining(medicoId.toString());
    }
}
