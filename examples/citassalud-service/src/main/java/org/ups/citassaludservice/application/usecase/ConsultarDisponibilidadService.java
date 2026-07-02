package org.ups.citassaludservice.application.usecase;

import org.ups.citassaludservice.application.port.in.ConsultarDisponibilidadUseCase;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.domain.FranjaHoraria;
import org.ups.citassaludservice.domain.exception.MedicoNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ConsultarDisponibilidadService implements ConsultarDisponibilidadUseCase {

    private final FranjaHorariaRepository franjaHorariaRepository;
    private final MedicoRepository medicoRepository;

    public ConsultarDisponibilidadService(FranjaHorariaRepository franjaHorariaRepository,
                                          MedicoRepository medicoRepository) {
        this.franjaHorariaRepository = franjaHorariaRepository;
        this.medicoRepository = medicoRepository;
    }

    @Override
    public List<FranjaHoraria> consultar(UUID medicoId, LocalDate fecha) {
        medicoRepository.findById(medicoId)
                .orElseThrow(() -> new MedicoNotFoundException(medicoId));
        return franjaHorariaRepository.findByMedicoIdAndFecha(medicoId, fecha);
    }
}
