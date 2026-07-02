package org.ups.citassaludservice.functional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citassaludservice.infrastructure.security.JwtService;

import java.time.Duration;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * @see <a href="specs/001-reserva-cita-online/spec.md">US-01</a>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ReservarCitaFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private static final String PACIENTE_ID = "550e8400-e29b-41d4-a716-446655440010";
    private static final String FRANJA_DISPONIBLE_ID = "550e8400-e29b-41d4-a716-446655440001";
    private static final String FRANJA_OCUPADA_ID = "550e8400-e29b-41d4-a716-446655440004";

    private String bearerToken() {
        return "Bearer " + jwtService.generarToken(UUID.fromString(PACIENTE_ID), Duration.ofMinutes(5));
    }

    @Test
    void should_return_201_with_cita_when_franja_available() throws Exception {
        String body = """
                {"pacienteId":"%s","franjaId":"%s"}
                """.formatted(PACIENTE_ID, FRANJA_DISPONIBLE_ID);

        mockMvc.perform(post("/api/v1/citas")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.pacienteId").value(PACIENTE_ID))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void should_return_409_with_alternatives_when_franja_already_taken() throws Exception {
        String body = """
                {"pacienteId":"%s","franjaId":"%s"}
                """.formatted(PACIENTE_ID, FRANJA_OCUPADA_ID);

        mockMvc.perform(post("/api/v1/citas")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.franjaSolicitadaId").value(FRANJA_OCUPADA_ID))
                .andExpect(jsonPath("$.alternativas").isArray());
    }

    @Test
    void should_return_401_when_no_token_provided() throws Exception {
        String body = """
                {"pacienteId":"%s","franjaId":"%s"}
                """.formatted(PACIENTE_ID, FRANJA_DISPONIBLE_ID);

        mockMvc.perform(post("/api/v1/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }
}
