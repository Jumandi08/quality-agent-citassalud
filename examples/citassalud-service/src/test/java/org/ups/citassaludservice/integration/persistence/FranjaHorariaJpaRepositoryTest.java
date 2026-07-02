package org.ups.citassaludservice.integration.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.ups.citassaludservice.adapters.persistence.FranjaHorariaJpaRepository;
import org.ups.citassaludservice.adapters.persistence.MedicoJpaRepository;
import org.ups.citassaludservice.adapters.persistence.entity.MedicoEntity;

import jakarta.persistence.OptimisticLockException;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@DataJpaTest
@Sql(scripts = {"/db/schema.sql", "/db/data.sql"})
class FranjaHorariaJpaRepositoryTest {

    @Autowired
    private FranjaHorariaJpaRepository franjaRepo;

    @Autowired
    private MedicoJpaRepository medicoRepo;

    private static final UUID MEDICO_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440002");
    private static final LocalDate FECHA = LocalDate.of(2026, 7, 15);

    @Test
    @DisplayName("Given a medico with seeded franjas, When findByMedicoIdAndFecha, Then returns all 3 franjas")
    void should_return_seeded_franjas_when_queried_by_medico_and_fecha() {
        var franjas = franjaRepo.findByMedicoIdAndFecha(MEDICO_ID, FECHA);

        assertThat(franjas).hasSize(3);
    }

    @Test
    @DisplayName("Given an available franja, When saved with disponible=false, Then version increments")
    void should_increment_version_when_franja_saved() {
        var franja = franjaRepo.findById(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))
                .orElseThrow();
        long versionAntes = franja.getVersion();

        franja.setDisponible(false);
        franjaRepo.saveAndFlush(franja);

        var updated = franjaRepo.findById(franja.getId()).orElseThrow();
        assertThat(updated.getVersion()).isGreaterThan(versionAntes);
    }
}
