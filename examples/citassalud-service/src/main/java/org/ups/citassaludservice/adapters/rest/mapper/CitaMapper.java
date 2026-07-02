package org.ups.citassaludservice.adapters.rest.mapper;

import org.springframework.stereotype.Component;
import org.ups.citassaludservice.adapters.rest.generated.model.CitaResponse;
import org.ups.citassaludservice.adapters.rest.generated.model.DisponibilidadResponse;
import org.ups.citassaludservice.adapters.rest.generated.model.FranjaHorariaDto;
import org.ups.citassaludservice.adapters.rest.generated.model.FranjaNoDisponibleResponse;
import org.ups.citassaludservice.domain.Cita;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.exception.FranjaNoDisponibleException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Component
public class CitaMapper {

    public FranjaHorariaDto toDto(FranjaHoraria f) {
        var dto = new FranjaHorariaDto();
        dto.setId(f.getId());
        dto.setMedicoId(f.getMedicoId());
        dto.setFecha(f.getFecha());
        dto.setHoraInicio(f.getHoraInicio().toString());
        dto.setHoraFin(f.getHoraFin().toString());
        dto.setDisponible(f.isDisponible());
        return dto;
    }

    public CitaResponse toCitaResponse(Cita cita, FranjaHoraria franja) {
        var response = new CitaResponse();
        response.setId(cita.getId());
        response.setPacienteId(cita.getPacienteId());
        response.setMedicoId(cita.getMedicoId());
        response.setFranja(toDto(franja));
        response.setEstado(CitaResponse.EstadoEnum.fromValue(cita.getEstado().name()));
        response.setFechaCreacion(cita.getFechaCreacion().atOffset(ZoneOffset.UTC));
        return response;
    }

    public DisponibilidadResponse toDisponibilidadResponse(UUID medicoId, LocalDate fecha,
                                                            List<FranjaHoraria> franjas) {
        var response = new DisponibilidadResponse();
        response.setMedicoId(medicoId);
        response.setFecha(fecha);
        response.setFranjas(franjas.stream().map(this::toDto).toList());
        return response;
    }

    public FranjaNoDisponibleResponse toFranjaNoDisponibleResponse(FranjaNoDisponibleException ex) {
        var response = new FranjaNoDisponibleResponse();
        response.setFranjaSolicitadaId(ex.getFranjaId());
        response.setMensaje("La franja seleccionada ya no está disponible. Por favor elige otra opción.");
        response.setAlternativas(ex.getAlternativas().stream().map(this::toDto).toList());
        return response;
    }
}
