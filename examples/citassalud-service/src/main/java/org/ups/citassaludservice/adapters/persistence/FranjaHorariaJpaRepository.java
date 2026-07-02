package org.ups.citassaludservice.adapters.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.ups.citassaludservice.adapters.persistence.entity.FranjaHorariaEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FranjaHorariaJpaRepository extends JpaRepository<FranjaHorariaEntity, UUID> {

    @Query("SELECT f FROM FranjaHorariaEntity f WHERE f.medico.id = :medicoId AND f.fecha = :fecha")
    List<FranjaHorariaEntity> findByMedicoIdAndFecha(
            @Param("medicoId") UUID medicoId, @Param("fecha") LocalDate fecha);
}
