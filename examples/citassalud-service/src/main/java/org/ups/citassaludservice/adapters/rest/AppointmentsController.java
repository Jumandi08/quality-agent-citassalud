package org.ups.citassaludservice.adapters.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.ups.citassaludservice.adapters.rest.generated.CitasApiDelegate;
import org.ups.citassaludservice.adapters.rest.generated.model.CitaResponse;
import org.ups.citassaludservice.adapters.rest.generated.model.ReservarCitaRequest;
import org.ups.citassaludservice.adapters.rest.mapper.CitaMapper;
import org.ups.citassaludservice.application.port.in.ReservarCitaUseCase;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;

@Service
public class AppointmentsController implements CitasApiDelegate {

    private final ReservarCitaUseCase reservarCita;
    private final FranjaHorariaRepository franjaHorariaRepository;
    private final CitaMapper citaMapper;

    public AppointmentsController(ReservarCitaUseCase reservarCita,
                                  FranjaHorariaRepository franjaHorariaRepository,
                                  CitaMapper citaMapper) {
        this.reservarCita = reservarCita;
        this.franjaHorariaRepository = franjaHorariaRepository;
        this.citaMapper = citaMapper;
    }

    @Override
    public ResponseEntity<CitaResponse> reservarCita(ReservarCitaRequest request) {
        var cita = reservarCita.reservar(request.getPacienteId(), request.getFranjaId());
        var franja = franjaHorariaRepository.findById(cita.getFranjaId())
                .orElseThrow(() -> new IllegalStateException("Franja not found after save"));
        return ResponseEntity.status(201).body(citaMapper.toCitaResponse(cita, franja));
    }
}
