# Implementation Plan: Reserva de Cita en Línea 24/7

**Branch**: `001-reserva-cita-online` | **Date**: 2026-06-27 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-reserva-cita-online/spec.md`

## Summary

Implementar el caso de uso US-01 que permite a un paciente autenticado reservar una cita médica
en línea en cualquier momento del día (24/7), garantizando integridad de agenda (sin doble
reserva), notificación por WhatsApp (stub) y rechazo con alternativas cuando la franja ya está
ocupada. Se sigue Clean Architecture con Spring Boot 4.1.0 / Java 21, API First con OpenAPI 3.1
y cobertura ≥ 80% validada por JaCoCo.

## Technical Context

**Language/Version**: Java 21 (LTS) + Spring Boot 4.1.0

**Primary Dependencies**:
- Spring Web MVC (REST controllers)
- Spring Data JPA (repositorios)
- H2 Database (desarrollo/pruebas en memoria)
- Lombok (reducción de boilerplate)
- openapi-generator-gradle-plugin (stubs desde contrato)
- JaCoCo (cobertura)
- ArchUnit (validación arquitectural en pruebas)
- JUnit 5 + Mockito + AssertJ (pruebas BDD)

**Storage**: H2 en memoria (desarrollo); PostgreSQL compatible por diseño (Clean Architecture)

**Testing**: JUnit 5 (`useJUnitPlatform()`), Mockito, AssertJ; `@WebMvcTest` para slice tests,
`@DataJpaTest` para repositorios, `@SpringBootTest` para pruebas funcionales

**Target Platform**: JVM / Linux server (microservicio Spring Boot)

**Project Type**: Web service REST (microservicio)

**Performance Goals**:
- Reserva completada en < 3 min (SC-001)
- Notificación WhatsApp enviada en < 30 s (SC-003)
- Cero reservas duplicadas (SC-005)

**Constraints**:
- Clean Architecture: dependencias solo hacia adentro
- API First: contrato OpenAPI antes de implementación
- JaCoCo ≥ 80% global y por clase
- ArchUnit valida la Dependency Rule en tiempo de test

**Scale/Scope**: Microservicio académico; carga baja; 2 endpoints REST

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Pregunta gate | Estado |
|-----------|---------------|--------|
| I. Clean Architecture | Las capas domain/application/adapters/infrastructure están identificadas. La Dependency Rule se valida con ArchUnit. Ninguna capa interna referencia capas externas. | ✅ PASS |
| II. BDD Testing | Pruebas unitarias, integración y funcionales planificadas con estructura Given/When/Then. Naming BDD `should_X_when_Y`. | ✅ PASS |
| III. SOLID / YAGNI / DRY | Diseño mínimo para US-01 (YAGNI). Un caso de uso por clase. Puertos e interfaces segregadas (ISP). Sin duplicación prevista. | ✅ PASS |
| IV. API First | Contrato OpenAPI 3.1 generado ANTES de la implementación. `openapi-generator-gradle-plugin` configurado con `delegatePattern=true`. | ✅ PASS |
| V. Quality Metrics | JaCoCo configurado con umbrales ≥ 80% global y por clase. `check` task bloquea el build. Código generado excluido del análisis. | ✅ PASS |

## Project Structure

### Documentation (this feature)

```text
specs/001-reserva-cita-online/
├── plan.md          # Este archivo
├── spec.md          # Especificación de usuario
├── research.md      # Decisiones de investigación (Phase 0)
├── data-model.md    # Modelo de datos (Phase 1)
├── quickstart.md    # Guía de validación (Phase 1)
├── contracts/
│   └── appointments-api.yml   # Contrato OpenAPI 3.1
└── tasks.md         # Generado por /speckit-tasks
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/org/ups/citassaludservice/
│   │   ├── domain/
│   │   │   ├── Paciente.java
│   │   │   ├── Medico.java
│   │   │   ├── FranjaHoraria.java
│   │   │   ├── Cita.java
│   │   │   ├── EstadoCita.java
│   │   │   └── exception/
│   │   │       ├── FranjaNoDisponibleException.java
│   │   │       └── MedicoNotFoundException.java
│   │   ├── application/
│   │   │   ├── port/
│   │   │   │   ├── in/
│   │   │   │   │   ├── ConsultarDisponibilidadUseCase.java
│   │   │   │   │   └── ReservarCitaUseCase.java
│   │   │   │   └── out/
│   │   │   │       ├── FranjaHorariaRepository.java
│   │   │   │       ├── CitaRepository.java
│   │   │   │       ├── PacienteRepository.java
│   │   │   │       ├── MedicoRepository.java
│   │   │   │       └── NotificacionWhatsAppPort.java
│   │   │   └── usecase/
│   │   │       ├── ConsultarDisponibilidadService.java
│   │   │       └── ReservarCitaService.java
│   │   ├── adapters/
│   │   │   ├── rest/
│   │   │   │   ├── AppointmentsController.java
│   │   │   │   └── mapper/
│   │   │   │       └── CitaMapper.java
│   │   │   └── persistence/
│   │   │       ├── FranjaHorariaJpaRepository.java
│   │   │       ├── CitaJpaRepository.java
│   │   │       ├── PacienteJpaRepository.java
│   │   │       ├── MedicoJpaRepository.java
│   │   │       └── entity/
│   │   │           ├── FranjaHorariaEntity.java
│   │   │           ├── CitaEntity.java
│   │   │           ├── PacienteEntity.java
│   │   │           └── MedicoEntity.java
│   │   └── infrastructure/
│   │       ├── config/
│   │       │   ├── OpenApiConfig.java
│   │       │   └── JpaConfig.java
│   │       └── notification/
│   │           └── WhatsAppNotificationStub.java
│   └── resources/
│       ├── openapi/
│       │   └── appointments-api.yml      ← copia del contrato generado
│       ├── db/
│       │   ├── schema.sql                ← DDL: CREATE TABLE para todas las entidades
│       │   └── data.sql                  ← Seed data: médico, paciente y franjas de prueba
│       └── application.properties
└── test/
    └── java/org/ups/citassaludservice/
        ├── unit/
        │   ├── domain/
        │   │   └── FranjaHorariaTest.java
        │   └── application/
        │       ├── ConsultarDisponibilidadServiceTest.java
        │       └── ReservarCitaServiceTest.java
        ├── integration/
        │   ├── persistence/
        │   │   └── FranjaHorariaJpaRepositoryTest.java
        │   └── usecase/
        │       └── ReservarCitaIntegrationTest.java
        └── functional/
            ├── ConsultarDisponibilidadFunctionalTest.java
            ├── ReservarCitaFunctionalTest.java
            └── architecture/
                └── ArchitectureTest.java
```

**Structure Decision**: Proyecto único con separación por capas Clean Architecture bajo
`org.ups.citassaludservice`. Los tests siguen la misma separación en `unit/`, `integration/`
y `functional/`.

**DB Init Decision**: Los scripts de inicialización se ubican en `src/main/resources/db/`
y se activan con la propiedad `spring.sql.init.schema-locations=classpath:db/schema.sql`
y `spring.sql.init.data-locations=classpath:db/data.sql` en `application.properties`.
Spring Boot ejecuta `schema.sql` primero (DDL) y luego `data.sql` (seed data).
`spring.jpa.hibernate.ddl-auto=none` (evita conflicto con DDL manual).
`spring.sql.init.mode=always` activa la inicialización en cada arranque (H2 en memoria).

## Complexity Tracking

> No hay violaciones de la constitución. Esta sección no aplica.

## Phase 0: Research — Completed

Ver [research.md](research.md) para el log completo de decisiones.

Resoluciones clave:
- Stack: Java 21 + Spring Boot 4.1.0 (ya definido en proyecto)
- Anti-double-booking: Optimistic Locking (`@Version`) + constraint único en BD
- WhatsApp: Puerto de salida + stub en infrastructure (integración real fuera de alcance)
- Stubs OpenAPI: `openapi-generator-gradle-plugin` con `delegatePattern=true`
- ArchUnit: clase de prueba `ArchitectureTest` valida Dependency Rule

## Phase 1: Design & Contracts — Completed

### Artefactos generados

| Artefacto | Ruta | Descripción |
|-----------|------|-------------|
| Modelo de datos | `specs/001-reserva-cita-online/data-model.md` | 4 entidades, relaciones, reglas de validación |
| Contrato OpenAPI | `specs/001-reserva-cita-online/contracts/appointments-api.yml` | 2 endpoints: GET disponibilidad, POST reservar cita |
| Quickstart | `specs/001-reserva-cita-online/quickstart.md` | Guía de validación end-to-end |

### Endpoints definidos (API First)

| Método | Path | Caso de uso | Respuestas |
|--------|------|-------------|------------|
| `GET` | `/api/v1/medicos/{medicoId}/disponibilidad?fecha=` | ConsultarDisponibilidad | 200, 400, 401, 404 |
| `POST` | `/api/v1/citas` | ReservarCita | 201, 400, 401, 409 |

### Puertos (Ports & Adapters)

**Puertos de entrada (in-ports / use cases)**:
- `ConsultarDisponibilidadUseCase` — retorna franjas horarias (disponibles y ocupadas) de un médico para una fecha
- `ReservarCitaUseCase` — crea una cita o lanza `FranjaNoDisponibleException`

**Puertos de salida (out-ports / driven adapters)**:
- `FranjaHorariaRepository` — consulta y actualiza franjas (implementado con JPA)
- `CitaRepository` — persiste la cita (implementado con JPA)
- `PacienteRepository` — consulta paciente por id (implementado con JPA)
- `MedicoRepository` — consulta médico por id (implementado con JPA)
- `NotificacionWhatsAppPort` — envía confirmación (implementado con stub en dev)

### Flujo de ReservarCita (Use Case)

```
1. Validar que pacienteId y franjaId existan (PacienteRepository, FranjaHorariaRepository)
2. Verificar FranjaHoraria.disponible == true → si false: lanzar FranjaNoDisponibleException
3. Marcar FranjaHoraria.disponible = false (con Optimistic Locking)
4. Crear y persistir Cita (CitaRepository)
5. Enviar notificación (NotificacionWhatsAppPort)
6. Retornar Cita creada
```

Si `OptimisticLockException` en paso 3 → tratar como `FranjaNoDisponibleException` (condición de carrera).

### Configuración de build requerida

```groovy
// build.gradle — añadir a los plugins
id 'org.openapitools.generator' version '7.x.x'

// Tarea openApiGenerate
openApiGenerate {
    generatorName = "spring"
    inputSpec = "$rootDir/src/main/resources/openapi/appointments-api.yml"
    outputDir = "$buildDir/generated"
    apiPackage = "org.ups.citassaludservice.adapters.rest.generated"
    modelPackage = "org.ups.citassaludservice.adapters.rest.generated.model"
    configOptions = [delegatePattern: "true", useSpringBoot3: "true", useTags: "true"]
}

// JaCoCo
jacoco { toolVersion = "0.8.12" }
jacocoTestReport {
    dependsOn test
    reports { xml.required = true; html.required = true }
    afterEvaluate {
        classDirectories.setFrom(files(classDirectories.files.collect {
            fileTree(dir: it, exclude: [
                "org/ups/citassaludservice/adapters/rest/generated/**"
            ])
        }))
    }
}
jacocoTestCoverageVerification {
    violationRules {
        rule { limit { minimum = 0.80 } }
        rule { element = 'CLASS'; limit { minimum = 0.80 } }
    }
}
tasks.named('check') { dependsOn jacocoTestCoverageVerification }

// Dependencias adicionales
dependencies {
    testImplementation 'com.tngtech.archunit:archunit-junit5:1.3.0'
    testImplementation 'org.mockito:mockito-core'
    testImplementation 'org.assertj:assertj-core'
}
```
