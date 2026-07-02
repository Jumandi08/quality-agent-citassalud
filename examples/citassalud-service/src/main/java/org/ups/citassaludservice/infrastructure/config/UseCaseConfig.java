package org.ups.citassaludservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ups.citassaludservice.application.port.out.CitaRepository;
import org.ups.citassaludservice.application.port.out.FranjaHorariaRepository;
import org.ups.citassaludservice.application.port.out.MedicoRepository;
import org.ups.citassaludservice.application.port.out.NotificacionWhatsAppPort;
import org.ups.citassaludservice.application.port.out.PacienteRepository;
import org.ups.citassaludservice.application.usecase.ConsultarDisponibilidadService;
import org.ups.citassaludservice.application.usecase.ReservarCitaService;

@Configuration
public class UseCaseConfig {

    @Bean
    public ConsultarDisponibilidadService consultarDisponibilidadService(
            FranjaHorariaRepository franjaHorariaRepository,
            MedicoRepository medicoRepository) {
        return new ConsultarDisponibilidadService(franjaHorariaRepository, medicoRepository);
    }

    @Bean
    public ReservarCitaService reservarCitaService(
            PacienteRepository pacienteRepository,
            FranjaHorariaRepository franjaHorariaRepository,
            MedicoRepository medicoRepository,
            CitaRepository citaRepository,
            NotificacionWhatsAppPort notificacionWhatsAppPort) {
        return new ReservarCitaService(pacienteRepository, franjaHorariaRepository,
                medicoRepository, citaRepository, notificacionWhatsAppPort);
    }
}
