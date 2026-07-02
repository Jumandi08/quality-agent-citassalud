package org.ups.citassaludservice.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI citasSaludOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CitasSalud Appointments API")
                        .version("1.0.0")
                        .description("API para la gestión de reservas de citas médicas en línea 24/7"));
    }
}
