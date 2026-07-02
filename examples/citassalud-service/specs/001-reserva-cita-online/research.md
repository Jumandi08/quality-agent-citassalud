# Research: Reserva de Cita en Línea 24/7

**Feature**: US-01 | **Date**: 2026-06-27

## Decision Log

### D-01: Stack tecnológico

- **Decision**: Java 21 + Spring Boot 4.1.0 + Spring Data JPA + Spring MVC
- **Rationale**: Ya definido en el proyecto (`build.gradle`). Spring Boot 4.x requiere
  Java 21+ y usa Jakarta EE 10. Es el stack estándar para microservicios REST en el contexto
  académico y empresarial.
- **Alternatives considered**: Quarkus, Micronaut — descartados porque el proyecto ya tiene
  Spring Boot inicializado.

### D-02: Base de datos

- **Decision**: H2 (desarrollo/pruebas) con posibilidad de migrar a PostgreSQL en producción.
- **Rationale**: H2 ya está en `build.gradle` como dependencia runtime. Permite pruebas de
  integración rápidas sin contenedor externo. La arquitectura limpia (ports & adapters) permite
  intercambiar la implementación de repositorio sin tocar el dominio.
- **Alternatives considered**: PostgreSQL con Testcontainers — preferido para producción, pero
  fuera del alcance académico actual.

### D-03: Mecanismo anti-doble-reserva (concurrencia)

- **Decision**: Bloqueo optimista (Optimistic Locking) con `@Version` en la entidad
  `FranjaHoraria` + constraint único en base de datos `(medico_id, fecha, hora_inicio)`.
- **Rationale**: Para el volumen esperado, el bloqueo optimista evita contención innecesaria.
  Si dos pacientes intentan reservar simultáneamente, uno obtendrá `OptimisticLockException`
  que se traduce en rechazo con mensaje de "franja no disponible". El constraint de BD es la
  red de seguridad definitiva.
- **Alternatives considered**: Bloqueo pesimista (`SELECT FOR UPDATE`) — mayor contención,
  innecesario para este volumen. Colas/sagas — complejidad excesiva (viola YAGNI).

### D-04: Notificación WhatsApp

- **Decision**: Puerto de salida (output port) `NotificacionWhatsAppPort` en capa `application/`,
  con implementación simulada (stub) en `infrastructure/` que registra en log. Integración real
  con WhatsApp Business API fuera del alcance de esta historia.
- **Rationale**: El spec asume que el servicio WhatsApp ya existe en la plataforma. Definir un
  puerto permite TDD sin dependencia externa. La implementación real se inyecta en producción
  sin modificar el caso de uso.
- **Alternatives considered**: Llamada directa a API de Twilio/Meta — viola Dependency Rule de
  Clean Architecture al acoplar el Use Case a una librería externa.

### D-05: Estructura de capas (Clean Architecture)

- **Decision**: Cuatro paquetes bajo `org.ups.citassaludservice`:
  `domain`, `application`, `adapters`, `infrastructure`.
- **Rationale**: Cumple el principio I de la constitución. ArchUnit validará que no haya
  dependencias inversas en tiempo de prueba.
- **Alternatives considered**: Estructura por feature (vertical slices) — descartada porque
  el proyecto es un microservicio pequeño donde la separación por capa es más clara.

### D-06: Generación de stubs OpenAPI

- **Decision**: `openapi-generator-gradle-plugin` con generador `spring` y `delegatePattern=true`.
  El contrato estará en `src/main/resources/openapi/appointments-api.yml`.
- **Rationale**: Cumple el principio IV de la constitución. Los controladores implementan la
  interfaz `*ApiDelegate` generada; no se toca código generado manualmente.
- **Alternatives considered**: Springdoc (generate-from-code) — viola API First; la
  constitución prohíbe derivar el contrato retroactivamente.

### D-07: Framework de pruebas BDD

- **Decision**: JUnit 5 + Mockito + AssertJ para unit/integration tests con naming BDD
  `should_X_when_Y`. Cucumber opcional para pruebas funcionales (fuera del alcance de esta
  historia; las pruebas funcionales usan MockMvc con métodos Given/When/Then explícitos).
- **Rationale**: Cumple el principio II. Cucumber añade complejidad (Gherkin runner, feature
  files) que puede diferirse sin perder la estructura BDD en los tests de MockMvc.
- **Alternatives considered**: Cucumber desde el inicio — válido pero implica más setup;
  diferido para no violar YAGNI.

### D-08: Cobertura y reportes

- **Decision**: JaCoCo con umbrales ≥ 80% global y por clase, generación de reporte HTML+XML,
  exclusión de clases generadas por openapi-generator.
- **Rationale**: Principio V de la constitución. El task `check` falla si no se alcanza el
  umbral.
- **Alternatives considered**: Jacoco con umbral solo global — insuficiente según la
  constitución que exige también per-class.

### D-09: Validación de arquitectura

- **Decision**: ArchUnit como dependencia de test, con una clase `ArchitectureTest` que valida
  la Dependency Rule (dominio no importa application, application no importa adapters ni
  infrastructure, etc.).
- **Rationale**: Automatiza el gate de Clean Architecture sin depender de revisión manual.
- **Alternatives considered**: Solo revisión manual en PR — no garantizable; viola el espíritu
  del principio I.
