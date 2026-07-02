package org.ups.citassaludservice.adapters.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.ups.citassaludservice.adapters.rest.generated.DisponibilidadApiDelegate;
import org.ups.citassaludservice.adapters.rest.generated.model.DisponibilidadResponse;
import org.ups.citassaludservice.adapters.rest.mapper.CitaMapper;
import org.ups.citassaludservice.application.port.in.ConsultarDisponibilidadUseCase;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class DisponibilidadController implements DisponibilidadApiDelegate {

    private final ConsultarDisponibilidadUseCase consultarDisponibilidad;
    private final CitaMapper citaMapper;

    public DisponibilidadController(ConsultarDisponibilidadUseCase consultarDisponibilidad,
                                    CitaMapper citaMapper) {
        this.consultarDisponibilidad = consultarDisponibilidad;
        this.citaMapper = citaMapper;
    }

    @Override
    public ResponseEntity<DisponibilidadResponse> consultarDisponibilidad(UUID medicoId, LocalDate fecha) {
        var franjas = consultarDisponibilidad.consultar(medicoId, fecha);
        return ResponseEntity.ok(citaMapper.toDisponibilidadResponse(medicoId, fecha, franjas));
    }
}
