package org.ups.citassaludservice.functional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citassaludservice.infrastructure.security.JwtService;

import java.time.Duration;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ConsultarDisponibilidadFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private static final String MEDICO_ID = "550e8400-e29b-41d4-a716-446655440002";
    private static final String PACIENTE_ID = "550e8400-e29b-41d4-a716-446655440010";

    private String bearerToken() {
        return "Bearer " + jwtService.generarToken(UUID.fromString(PACIENTE_ID), Duration.ofMinutes(5));
    }

    @Test
    void should_return_200_with_franjas_when_medico_exists() throws Exception {
        mockMvc.perform(get("/api/v1/medicos/{medicoId}/disponibilidad", MEDICO_ID)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .param("fecha", "2026-07-15")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.medicoId").value(MEDICO_ID))
                .andExpect(jsonPath("$.fecha").value("2026-07-15"))
                .andExpect(jsonPath("$.franjas").isArray())
                .andExpect(jsonPath("$.franjas.length()").value(3));
    }

    @Test
    void should_return_404_when_medico_not_found() throws Exception {
        mockMvc.perform(get("/api/v1/medicos/{medicoId}/disponibilidad",
                        "00000000-0000-0000-0000-000000000000")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .param("fecha", "2026-07-15")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void should_return_401_when_no_token_provided() throws Exception {
        mockMvc.perform(get("/api/v1/medicos/{medicoId}/disponibilidad", MEDICO_ID)
                        .param("fecha", "2026-07-15")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
