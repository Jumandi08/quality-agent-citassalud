package org.ups.citassaludservice.infrastructure.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "org.ups.citassaludservice.adapters.persistence")
@EntityScan(basePackages = "org.ups.citassaludservice.adapters.persistence.entity")
public class JpaConfig {
}
