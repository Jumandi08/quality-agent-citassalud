---

description: "Task list for Reserva de Cita en Línea 24/7"
---

# Tasks: Reserva de Cita en Línea 24/7

**Input**: Design documents from `specs/001-reserva-cita-online/`

**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅

**Tests**: BDD tests are REQUIRED by the project constitution (Principle II). All three levels (unit, integration, functional) are mandatory.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to ([US1], [US2])
- Exact file paths included in all descriptions

## Path Conventions

- Source: `src/main/java/org/ups/citassaludservice/`
- Tests: `src/test/java/org/ups/citassaludservice/`
- Resources: `src/main/resources/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization — build tooling, OpenAPI contract in place, DB init scripts, and baseline configuration ready before any feature code is written.

- [X] T001 Configure `build.gradle`: add `openapi-generator-gradle-plugin 7.6.0`, JaCoCo 0.8.12, ArchUnit 1.3.0, Mockito, AssertJ dependencies; wire `openApiGenerate` task with `delegatePattern=true`, `useSpringBoot3=true`; configure JaCoCo thresholds ≥ 80% global & per-class; exclude generated code from JaCoCo analysis; make `check` depend on `jacocoTestCoverageVerification`
- [X] T002 Copy OpenAPI contract to `src/main/resources/openapi/appointments-api.yml` (source: `specs/001-reserva-cita-online/contracts/appointments-api.yml`)
- [X] T003 Configure `src/main/resources/application.properties`: H2 in-memory datasource, `spring.jpa.hibernate.ddl-auto=none`, `spring.sql.init.mode=always`, SQL init scripts, H2 console enabled, `spring.jpa.defer-datasource-initialization=true`
- [X] T004 Create `src/main/resources/db/schema.sql`: DDL `CREATE TABLE IF NOT EXISTS` for `paciente`, `medico`, `franja_horaria` (with version + unique constraint), `cita` (with UNIQUE franja_id); H2-compatible SQL
- [X] T005 Create `src/main/resources/db/data.sql`: `MERGE INTO` (idempotent) 1 `paciente` row, 1 `medico` row, 3 `franja_horaria` rows (2 disponible=true, 1 disponible=false) with UUIDs matching `quickstart.md` examples

**Checkpoint**: `./gradlew openApiGenerate` succeeds — generated stubs appear under `build/generated/`. `./gradlew bootRun` starts without errors and H2 tables are created with seed data.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core domain objects, out-ports (interfaces), JPA entities, and infrastructure stubs that ALL user stories depend on. Nothing can be built until this phase is complete.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [X] T006 [P] Create domain entity `src/main/java/org/ups/citassaludservice/domain/Paciente.java`: fields `id (UUID)`, `nombre (String)`, `telefonoWa (String)`; no framework imports
- [X] T007 [P] Create domain entity `src/main/java/org/ups/citassaludservice/domain/Medico.java`: fields `id (UUID)`, `nombre (String)`, `especialidad (String)`, `consultorio (String)`; no framework imports
- [X] T008 [P] Create domain entity `src/main/java/org/ups/citassaludservice/domain/FranjaHoraria.java`: fields `id (UUID)`, `medicoId (UUID)`, `fecha (LocalDate)`, `horaInicio (LocalTime)`, `horaFin (LocalTime)`, `disponible (boolean)`, `version (Long)`; no framework imports
- [X] T009 [P] Create domain entity `src/main/java/org/ups/citassaludservice/domain/Cita.java`: fields `id (UUID)`, `pacienteId (UUID)`, `medicoId (UUID)`, `franjaId (UUID)`, `estado (EstadoCita)`, `fechaCreacion (LocalDateTime)`; no framework imports
- [X] T010 [P] Create domain enum `src/main/java/org/ups/citassaludservice/domain/EstadoCita.java`: values `CONFIRMADA`, `CANCELADA`
- [X] T011 [P] Create domain exception `src/main/java/org/ups/citassaludservice/domain/exception/FranjaNoDisponibleException.java`: extends `RuntimeException`; constructor accepts `franjaId (UUID)` and `alternativas (List<FranjaHoraria>)`; getters for both fields
- [X] T012 [P] Create domain exception `src/main/java/org/ups/citassaludservice/domain/exception/MedicoNotFoundException.java`: extends `RuntimeException`; constructor accepts `medicoId (UUID)`
- [X] T013 [P] Create out-port `src/main/java/org/ups/citassaludservice/application/port/out/FranjaHorariaRepository.java`: methods `Optional<FranjaHoraria> findById(UUID)`, `List<FranjaHoraria> findByMedicoIdAndFecha(UUID medicoId, LocalDate fecha)`, `FranjaHoraria save(FranjaHoraria)`
- [X] T014 [P] Create out-port `src/main/java/org/ups/citassaludservice/application/port/out/CitaRepository.java`: method `Cita save(Cita)`
- [X] T015 [P] Create out-port `src/main/java/org/ups/citassaludservice/application/port/out/PacienteRepository.java`: method `Optional<Paciente> findById(UUID)`
- [X] T016 [P] Create out-port `src/main/java/org/ups/citassaludservice/application/port/out/MedicoRepository.java`: method `Optional<Medico> findById(UUID)`
- [X] T017 [P] Create out-port `src/main/java/org/ups/citassaludservice/application/port/out/NotificacionWhatsAppPort.java`: method `void enviarConfirmacion(Cita cita, Paciente paciente, Medico medico)`
- [X] T018 [P] Create in-port `src/main/java/org/ups/citassaludservice/application/port/in/ConsultarDisponibilidadUseCase.java`: method `List<FranjaHoraria> consultar(UUID medicoId, LocalDate fecha)`
- [X] T019 [P] Create in-port `src/main/java/org/ups/citassaludservice/application/port/in/ReservarCitaUseCase.java`: method `Cita reservar(UUID pacienteId, UUID franjaId)`
- [X] T020 [P] Create JPA entity `src/main/java/org/ups/citassaludservice/adapters/persistence/entity/PacienteEntity.java`: `@Entity`, `@Table(name="paciente")`, maps all `Paciente` fields
- [X] T021 [P] Create JPA entity `src/main/java/org/ups/citassaludservice/adapters/persistence/entity/MedicoEntity.java`: `@Entity`, `@Table(name="medico")`, maps all `Medico` fields
- [X] T022 [P] Create JPA entity `src/main/java/org/ups/citassaludservice/adapters/persistence/entity/FranjaHorariaEntity.java`: `@Entity`, `@Table(name="franja_horaria", uniqueConstraints=...)`, `@Version Long version`, `@ManyToOne MedicoEntity medico`
- [X] T023 [P] Create JPA entity `src/main/java/org/ups/citassaludservice/adapters/persistence/entity/CitaEntity.java`: `@Entity`, `@Table(name="cita")`, `@Column(unique=true)` on `franjaId`; `@Enumerated(EnumType.STRING)` on `estado`
- [X] T024 [P] Create WhatsApp stub `src/main/java/org/ups/citassaludservice/infrastructure/notification/WhatsAppNotificationStub.java`: `@Component`, implements `NotificacionWhatsAppPort`; logs confirmation via `slf4j Logger`
- [X] T025 Create `src/main/java/org/ups/citassaludservice/infrastructure/config/JpaConfig.java`: `@Configuration`, `@EnableJpaRepositories`, `@EntityScan`
- [X] T026 Create ArchUnit test `src/test/java/org/ups/citassaludservice/functional/architecture/ArchitectureTest.java`: validates Dependency Rule — all 4 rules enforced; `@AnalyzeClasses` on base package; `@see` US-01

**Checkpoint**: `./gradlew compileJava compileTestJava` succeeds. H2 schema and seed data load correctly on `bootRun`.

---

## Phase 3: User Story 1 — Reserva exitosa de cita disponible (Priority: P1) 🎯 MVP

**Goal**: A patient can consult a doctor's availability and successfully book an available slot. The appointment is persisted, the slot is marked unavailable, and a WhatsApp notification (stub) is triggered. HTTP responses match the OpenAPI contract.

**Independent Test**: Run `./gradlew test`. Verify: `ReservarCitaFunctionalTest` → HTTP 201, slot flipped to `disponible=false` in H2, stub notification logged. `ConsultarDisponibilidadFunctionalTest` → HTTP 200 with seeded franjas.

### Tests for User Story 1 (BDD — Required by Constitution) ⚠️

> **NOTE: Write these tests FIRST and verify they FAIL before any implementation.**

- [X] T027 [P] [US1] Unit test `src/test/java/org/ups/citassaludservice/unit/domain/FranjaHorariaTest.java`: BDD tests — `should_be_available_when_created`, `should_mark_unavailable_when_booked`; pure domain, no Spring context; `@see` US-01
- [X] T028 [P] [US1] Unit test `src/test/java/org/ups/citassaludservice/unit/application/ConsultarDisponibilidadServiceTest.java`: BDD Mockito tests — `should_return_franjas_when_medico_exists`, `should_throw_MedicoNotFoundException_when_medico_not_found`; mock `FranjaHorariaRepository` + `MedicoRepository`; `@see` US-01
- [X] T029 [P] [US1] Unit test `src/test/java/org/ups/citassaludservice/unit/application/ReservarCitaServiceTest.java`: BDD Mockito tests — `should_create_cita_when_franja_available`, `should_send_whatsapp_notification_when_cita_created`, `should_throw_FranjaNoDisponibleException_when_franja_unavailable`, `should_treat_optimistic_lock_exception_as_unavailable`; `@see` US-01
- [X] T030 [P] [US1] Integration test `src/test/java/org/ups/citassaludservice/integration/persistence/FranjaHorariaJpaRepositoryTest.java`: `@DataJpaTest`; tests `findByMedicoIdAndFecha` returns seeded rows, `save` with version increment; `@DisplayName("Given … When … Then …")`; `@see` US-01
- [X] T031 [P] [US1] Integration test `src/test/java/org/ups/citassaludservice/integration/usecase/ReservarCitaIntegrationTest.java`: `@SpringBootTest`; wires real `ReservarCitaService` + H2; asserts `Cita` persisted and `FranjaHoraria.disponible=false`; `@see` US-01
- [X] T032 [P] [US1] Functional test `src/test/java/org/ups/citassaludservice/functional/ConsultarDisponibilidadFunctionalTest.java`: `@SpringBootTest(webEnvironment=RANDOM_PORT)` + MockMvc; `GET /api/v1/medicos/{medicoId}/disponibilidad?fecha=2026-07-15` → 200; response JSON matches `DisponibilidadResponse` schema; `@see` US-01
- [X] T033 [P] [US1] Functional test `src/test/java/org/ups/citassaludservice/functional/ReservarCitaFunctionalTest.java`: `@SpringBootTest` + MockMvc; `POST /api/v1/citas` with valid `pacienteId`+`franjaId` → 201; response matches `CitaResponse` schema; slot `disponible=false`; `@see` US-01

### Implementation for User Story 1

- [X] T034 [P] [US1] Implement JPA adapter `src/main/java/org/ups/citassaludservice/adapters/persistence/FranjaHorariaJpaRepository.java` + `FranjaHorariaRepositoryAdapter.java`: Spring Data JPA repository + adapter implementing out-port; `@Query` for `findByMedicoIdAndFecha`; domain ↔ entity mapping
- [X] T035 [P] [US1] Implement JPA adapter `src/main/java/org/ups/citassaludservice/adapters/persistence/CitaJpaRepository.java` + `CitaRepositoryAdapter.java`: Spring Data JPA + adapter implementing `CitaRepository`
- [X] T036 [P] [US1] Implement JPA adapter `src/main/java/org/ups/citassaludservice/adapters/persistence/PacienteJpaRepository.java` + `PacienteRepositoryAdapter.java`: Spring Data JPA + adapter implementing `PacienteRepository`
- [X] T037 [P] [US1] Implement JPA adapter `src/main/java/org/ups/citassaludservice/adapters/persistence/MedicoJpaRepository.java` + `MedicoRepositoryAdapter.java`: Spring Data JPA + adapter implementing `MedicoRepository`
- [X] T038 [US1] Implement use case `src/main/java/org/ups/citassaludservice/application/usecase/ConsultarDisponibilidadService.java`: plain class, implements `ConsultarDisponibilidadUseCase`; registered as `@Bean` in `UseCaseConfig`; throws `MedicoNotFoundException` if medico absent
- [X] T039 [US1] Implement use case `src/main/java/org/ups/citassaludservice/application/usecase/ReservarCitaService.java`: plain class, implements `ReservarCitaUseCase`; registered as `@Bean` in `UseCaseConfig`; full flow with Optimistic Lock handling
- [X] T040 [US1] Implement mapper `src/main/java/org/ups/citassaludservice/adapters/rest/mapper/CitaMapper.java`: maps `Cita` → `CitaResponse`; `FranjaHoraria` → `FranjaHorariaDto`; `FranjaNoDisponibleException` → `FranjaNoDisponibleResponse`; `@Component`
- [X] T041 [US1] Implement REST controllers `AppointmentsController.java` + `DisponibilidadController.java`: implement generated `CitasApiDelegate` and `DisponibilidadApiDelegate` separately; 200/201 responses; `@Service` beans
- [X] T042 [US1] Create global exception handler `src/main/java/org/ups/citassaludservice/infrastructure/config/GlobalExceptionHandler.java`: `@RestControllerAdvice`; maps `MedicoNotFoundException` → 404, `FranjaNoDisponibleException` → 409, generic → 500
- [X] T043 [US1] Create `src/main/java/org/ups/citassaludservice/infrastructure/config/OpenApiConfig.java` + `UseCaseConfig.java`: wires use case beans in infrastructure config

**Checkpoint**: `./gradlew test` with all US1 tests passes. `GET /api/v1/medicos/{id}/disponibilidad` → 200 and `POST /api/v1/citas` → 201 work end-to-end against seeded H2 data.

---

## Phase 4: User Story 2 — Intento de reserva en franja no disponible (Priority: P2)

**Goal**: When a patient attempts to book an already-taken slot (or loses a concurrent race), the system returns HTTP 409 with a descriptive message and a list of available alternative slots for the same doctor, matching the `FranjaNoDisponibleResponse` OpenAPI schema.

**Independent Test**: Pre-book a slot (or use the seed row with `disponible=false`), then `POST /api/v1/citas` with that slot's `franjaId`. Verify HTTP 409, non-empty `alternativas`, and response matches `FranjaNoDisponibleResponse` schema.

### Tests for User Story 2 (BDD — Required by Constitution) ⚠️

> **NOTE: Write these tests FIRST and verify they FAIL before implementation.**

- [X] T044 [P] [US2] Unit test addition in `ReservarCitaServiceTest.java`: `should_include_alternatives_when_franja_unavailable`; mock `findByMedicoIdAndFecha` to return 2 alternatives; assert `FranjaNoDisponibleException.getAlternativas()` contains them
- [X] T045 [P] [US2] Functional test addition in `ReservarCitaFunctionalTest.java`: `should_return_409_with_alternatives_when_franja_already_taken`; use seeded `disponible=false` row; asserts HTTP 409 with `FranjaNoDisponibleResponse` schema and non-empty `alternativas`

### Implementation for User Story 2

- [X] T046 [US2] `FranjaNoDisponibleException` already carries `franjaId` and `alternativas` from T011 — verified complete
- [X] T047 [US2] `ReservarCitaService` already queries alternatives when slot unavailable or `OptimisticLockException` caught — implemented in T039
- [X] T048 [US2] `CitaMapper.toFranjaNoDisponibleResponse` implemented in T040
- [X] T049 [US2] `GlobalExceptionHandler` handles `FranjaNoDisponibleException` → HTTP 409 — implemented in T042
- [X] T050 [US2] `ConsultarDisponibilidadService` returns ALL franjas (including `disponible=false`) — verified in T032 functional test (3 franjas returned)

**Checkpoint**: `./gradlew test` with all US2 tests passes. Second `POST /api/v1/citas` for occupied slot returns HTTP 409 with `alternativas`.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: JaCoCo coverage gate, ArchUnit dependency validation, and end-to-end smoke test per quickstart.

- [X] T051 [P] Verify JaCoCo thresholds: `./gradlew clean test jacocoTestReport jacocoTestCoverageVerification` — BUILD SUCCESSFUL. All classes ≥ 80%; generated code excluded
- [X] T052 [P] Run ArchUnit gate: all 4 Dependency Rule rules pass — domain, application, Spring isolation all verified
- [X] T053 Run full quickstart validation: `./gradlew bootRun`; Escenario 1 (`GET` → 200, `POST` → 201) ✅ and Escenario 2 (`POST` occupied → 409 with alternativas) ✅ verified via curl; WhatsApp stub log entry visible

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Phase 1 completion — BLOCKS all user stories
- **US1 (Phase 3)**: Depends on Phase 2 completion
- **US2 (Phase 4)**: Depends on Phase 3 completion (extends `ReservarCitaService` and exception types built in US1)
- **Polish (Phase 5)**: Depends on Phase 4 completion

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Phase 2 — no dependency on US2
- **User Story 2 (P2)**: Depends on US1 (`ReservarCitaService`, `FranjaNoDisponibleException`, `CitaMapper`, `GlobalExceptionHandler` all built in US1); independently testable once US1 is complete

### Within Each User Story

- BDD tests MUST be written first and MUST FAIL before implementation starts
- Domain entities/ports (Phase 2) before service implementations (Phase 3)
- Service implementations before REST controller
- REST controller + exception handler before functional tests pass

### Parallel Opportunities

- **Phase 1**: T001–T005 mostly sequential (build config before openApiGenerate before resources)
- **Phase 2**: T006–T024 all marked [P] — domain entities, ports, JPA entities can be written concurrently
- **Phase 3 tests**: T027–T033 all [P] — write all BDD tests in parallel before any implementation
- **Phase 3 JPA adapters**: T034–T037 all [P] — implement in parallel
- **Phase 4 tests**: T044–T045 [P] — write in parallel
- **Phase 5**: T051–T052 [P]

---

## Parallel Example: User Story 1

```bash
# Step 1 — Write all US1 BDD tests in parallel (must FAIL first):
Task T027: FranjaHorariaTest.java
Task T028: ConsultarDisponibilidadServiceTest.java
Task T029: ReservarCitaServiceTest.java
Task T030: FranjaHorariaJpaRepositoryTest.java
Task T031: ReservarCitaIntegrationTest.java
Task T032: ConsultarDisponibilidadFunctionalTest.java
Task T033: ReservarCitaFunctionalTest.java

# Step 2 — Implement JPA adapters in parallel (after tests written):
Task T034: FranjaHorariaJpaRepository.java
Task T035: CitaJpaRepository.java
Task T036: PacienteJpaRepository.java
Task T037: MedicoJpaRepository.java

# Step 3 — Implement services sequentially (depend on adapters):
Task T038: ConsultarDisponibilidadService.java
Task T039: ReservarCitaService.java
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001–T005)
2. Complete Phase 2: Foundational (T006–T026) — CRITICAL
3. Complete Phase 3: User Story 1 (T027–T043)
4. **STOP and VALIDATE**: `./gradlew test` green + quickstart Escenario 1 passes
5. Demo / submit MVP

### Incremental Delivery

1. Setup + Foundational → Foundation ready (H2 DB init confirmed)
2. User Story 1 → Test independently → Demo (booking end-to-end works with seeded data)
3. User Story 2 → Test independently → Demo (conflict + alternatives works)
4. Polish → JaCoCo ≥ 80% gate + ArchUnit gate both pass

---

## Notes

- [P] tasks = different files, no dependencies — safe to run concurrently
- [US1]/[US2] labels map each task to its user story for traceability
- Constitution requires BDD naming: `should_[expected_outcome]_when_[condition]`
- Constitution requires `@see` Javadoc in all test classes referencing US-01
- Generated code in `build/generated/` must NEVER be edited manually (Principle IV)
- JaCoCo excludes generated code from coverage analysis (Principle V)
- ArchUnit enforces Dependency Rule: `domain` ← `application` ← `adapters` ← `infrastructure`
- `spring.jpa.defer-datasource-initialization=true` is required so H2 schema is created before `data.sql` runs
- Use `MERGE INTO` (H2 syntax) in `data.sql` to keep seed inserts idempotent across test runs
- Spring Boot 4.x moved `@EntityScan` to `org.springframework.boot.persistence.autoconfigure`
- Spring Boot 4.x moved `@DataJpaTest` to `org.springframework.boot.data.jpa.test.autoconfigure`
- Spring Boot 4.x moved `@AutoConfigureMockMvc` to `org.springframework.boot.webmvc.test.autoconfigure`
- Use delegate-pattern with separate controllers per generated API interface to avoid `getRequest()` conflict
