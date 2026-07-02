package org.ups.citassaludservice.integration.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;
import org.ups.citassaludservice.application.port.in.ReservarCitaUseCase;
import org.ups.citassaludservice.adapters.persistence.FranjaHorariaJpaRepository;
import org.ups.citassaludservice.domain.EstadoCita;
import org.ups.citassaludservice.domain.exception.FranjaNoDisponibleException;

import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ReservarCitaIntegrationTest {

    @Autowired
    private ReservarCitaUseCase reservarCitaUseCase;

    @Autowired
    private FranjaHorariaJpaRepository franjaRepo;

    private static final UUID PACIENTE_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440010");
    private static final UUID FRANJA_DISPONIBLE_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID OTRA_FRANJA_MISMO_MEDICO_MISMO_DIA_ID =
            UUID.fromString("550e8400-e29b-41d4-a716-446655440003");

    @Test
    @DisplayName("Given available franja, When reservar is called, Then cita is persisted and franja marked unavailable")
    void should_persist_cita_and_mark_franja_unavailable_when_franja_available() {
        var cita = reservarCitaUseCase.reservar(PACIENTE_ID, FRANJA_DISPONIBLE_ID);

        assertThat(cita).isNotNull();
        assertThat(cita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(cita.getPacienteId()).isEqualTo(PACIENTE_ID);

        var franjaActualizada = franjaRepo.findById(FRANJA_DISPONIBLE_ID).orElseThrow();
        assertThat(franjaActualizada.isDisponible()).isFalse();
    }

    @Test
    @DisplayName("Given two patients reserving the same franja concurrently, When both threads race, Then only one cita is confirmed and the other is rejected")
    void should_confirm_only_one_reserva_when_two_threads_race_for_same_franja() throws InterruptedException {
        int numeroHilos = 2;

        var listoParaCompetir = new CountDownLatch(numeroHilos);
        var dispararAhora = new CountDownLatch(1);
        var resultados = new CopyOnWriteArrayList<Object>();
        var executor = Executors.newFixedThreadPool(numeroHilos);

        for (int i = 0; i < numeroHilos; i++) {
            executor.submit(() -> {
                listoParaCompetir.countDown();
                try {
                    dispararAhora.await();
                    resultados.add(reservarCitaUseCase.reservar(PACIENTE_ID, FRANJA_DISPONIBLE_ID));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (RuntimeException e) {
                    resultados.add(e);
                }
            });
        }

        listoParaCompetir.await();
        dispararAhora.countDown();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        long confirmadas = resultados.stream().filter(r -> r instanceof org.ups.citassaludservice.domain.Cita).count();
        long rechazadas = resultados.stream().filter(r -> r instanceof FranjaNoDisponibleException).count();

        assertThat(resultados).hasSize(numeroHilos);
        assertThat(confirmadas).isEqualTo(1);
        assertThat(rechazadas).isEqualTo(1);

        var franjaFinal = franjaRepo.findById(FRANJA_DISPONIBLE_ID).orElseThrow();
        assertThat(franjaFinal.isDisponible()).isFalse();
    }

    @Test
    @DisplayName("Given a patient with a confirmed cita, When reserving another franja with the same médico on the same day, Then the second cita is also confirmed")
    void should_allow_multiple_citas_for_same_paciente_and_medico_on_same_day() {
        var primeraCita = reservarCitaUseCase.reservar(PACIENTE_ID, FRANJA_DISPONIBLE_ID);
        var segundaCita = reservarCitaUseCase.reservar(PACIENTE_ID, OTRA_FRANJA_MISMO_MEDICO_MISMO_DIA_ID);

        assertThat(primeraCita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(segundaCita.getEstado()).isEqualTo(EstadoCita.CONFIRMADA);
        assertThat(segundaCita.getMedicoId()).isEqualTo(primeraCita.getMedicoId());
        assertThat(segundaCita.getPacienteId()).isEqualTo(primeraCita.getPacienteId());
    }
}
