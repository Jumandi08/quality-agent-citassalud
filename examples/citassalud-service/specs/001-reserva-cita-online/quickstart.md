# Quickstart: Reserva de Cita en Línea 24/7

**Feature**: US-01 | **Date**: 2026-06-27

## Prerequisitos

- Java 21 instalado (`java --version`)
- Gradle wrapper disponible en el proyecto (`./gradlew` o `gradlew.bat`)
- Puerto 8080 libre

## Arrancar la aplicación

```bash
# Desde la raíz del proyecto
./gradlew bootRun
```

La aplicación arranca con H2 en memoria. La consola H2 está disponible en
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`).

## Escenario 1 — Reserva exitosa (US1 P1)

### Paso 1: Consultar disponibilidad

```bash
GET http://localhost:8080/api/v1/medicos/{medicoId}/disponibilidad?fecha=2026-07-15
Authorization: Bearer <jwt-token>
```

**Resultado esperado** (`200 OK`):
```json
{
  "medicoId": "550e8400-e29b-41d4-a716-446655440002",
  "fecha": "2026-07-15",
  "franjas": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440001",
      "medicoId": "550e8400-e29b-41d4-a716-446655440002",
      "fecha": "2026-07-15",
      "horaInicio": "09:00",
      "horaFin": "09:30",
      "disponible": true
    }
  ]
}
```

### Paso 2: Reservar la cita

```bash
POST http://localhost:8080/api/v1/citas
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "pacienteId": "550e8400-e29b-41d4-a716-446655440010",
  "franjaId": "550e8400-e29b-41d4-a716-446655440001"
}
```

**Resultado esperado** (`201 Created`):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440099",
  "pacienteId": "550e8400-e29b-41d4-a716-446655440010",
  "medicoId": "550e8400-e29b-41d4-a716-446655440002",
  "franja": { ... },
  "estado": "CONFIRMADA",
  "fechaCreacion": "2026-06-27T03:15:00Z"
}
```

**Validar**: revisar el log de la aplicación para confirmar que se registró la
notificación WhatsApp (stub de notificación en entorno de desarrollo).

## Escenario 2 — Franja no disponible (US1 P2)

Repetir el `POST /api/v1/citas` con el mismo `franjaId` ya reservado.

**Resultado esperado** (`409 Conflict`):
```json
{
  "mensaje": "La franja seleccionada ya no está disponible. Por favor elige otra opción.",
  "franjaSolicitadaId": "550e8400-e29b-41d4-a716-446655440001",
  "alternativas": [ ... ]
}
```

## Ejecutar todas las pruebas

```bash
# Ejecutar pruebas + generar reporte JaCoCo
./gradlew clean test jacocoTestReport

# Verificar umbrales de cobertura (falla si < 80%)
./gradlew check
```

**Reporte de cobertura**: `build/reports/jacoco/test/html/index.html`

## Verificar arquitectura (ArchUnit)

Las pruebas de `ArchitectureTest` se ejecutan automáticamente con `./gradlew test`.
Si alguna capa importa algo de una capa exterior, el build falla con el mensaje de ArchUnit.

## Referencia de contratos

- OpenAPI spec: `specs/001-reserva-cita-online/contracts/appointments-api.yml`
- Modelo de datos: `specs/001-reserva-cita-online/data-model.md`
