# Quality & Governance Agent

> Unidad 3: Aseguramiento y gobernanza de la calidad , Maestría en Software, UPS.

---

## Objetivos cumplidos

| # | Objetivo específico | Cómo se cumple en este repositorio |
|---|---|---|
| 1 | Preparar el **proyecto de entrada**: servicio Spring Boot/Gradle ya implementado, con su `spec.md` de Spec Kit | `examples/citassalud-service/` — servicio de reserva de citas médicas completo, con `specs/001-reserva-cita-online/spec.md` (FR-001 a FR-008, acceptance scenarios, edge cases) |
| 2 | Configurar el Quality Agent con **CLAUDE.md, skill, subagentes, comandos, hooks y MCP** | `CLAUDE.md` (constitución); `.claude/skills/quality/SKILL.md`; `.claude/agents/auditor.md` + `security-reviewer.md`; `.claude/commands/quality/`; `.claude/hooks/quality-gate.py`; `.mcp.json` (servidor Semgrep) |
| 3 | Verificar el **pilar de Pruebas** con Gradle (`./gradlew test jacocoTestReport`) | El subagente `auditor` ejecuta la suite real y lee la cobertura del XML de JaCoCo — nunca la estima |
| 4 | Verificar el **pilar de Seguridad** mediante el **MCP de Semgrep** | El subagente `security-reviewer` invoca `mcp__semgrep__semgrep_scan` sobre `src/main/java`; cero críticas y cero secretos exigidos, cada hallazgo con archivo:línea |
| 5 | Verificar el **pilar de Criterios** cruzando cada `FR-xxx` y edge case del `spec.md` contra su prueba | El `auditor` recorre el spec y busca la prueba concreta que cubre cada requisito; sin prueba → `incumple`, nunca `cumple` por defecto |
| 6 | Consolidar la evidencia en un **veredicto trazable** (`verification.json`) sin inventar nada | `examples/citassalud-service/quality-output/verification.json` — cada afirmación cita su fuente (JaCoCo, Semgrep, el test exacto) |
| 7 | Implementar y **demostrar el gate**: provocar un bloqueo (caso de concurrencia sin prueba) y resolverlo | Ver evidencia visual abajo — 6 corridas documentadas, de `BLOQUEADO` a `APROBADO` |
| 8 | Comunicar el veredicto mediante el **reporte visual** (`report.html`) | `.claude/scripts/build-report.py` genera un dashboard HTML autocontenido con la misma regla del gate |

---

## Evidencia visual

### Demo del gate — bloqueo (objetivo 7)

El gate rechaza la escritura de `verification.json` porque el pilar de Criterios falla: FR-008 (integridad de agenda ante condición de carrera) solo tenía una prueba que **mockeaba** la excepción de concurrencia (Mockito), no una que la disparara con hilos reales — exactamente el caso que este estándar exige probar de verdad.

![Gate bloqueando por FR-008 sin prueba de concurrencia real](docs/images/gate-bloqueando.png)

---

### Demo del gate — resolución (objetivo 7)

Tras corregir el código (excepción de concurrencia mal tipada en `ReservarCitaService`, contenido incompleto de la notificación WhatsApp, ausencia total de autenticación) y añadir un test de concurrencia con `ExecutorService`/`CountDownLatch` sobre la misma franja, el gate vuelve a evaluar y aprueba.

![Gate aprobando tras corregir el código y las pruebas](docs/images/gate-aprobado.png)

---

### Reporte visual del veredicto (objetivo 8)

![Reporte HTML de calidad de citassalud-service](docs/images/reporte-citassalud.png)

---

## Qué es

Este agente es la fase **verify** de Spec-Driven Development: toma un servicio Spring Boot que ya fue implementado (la salida del Discovery Agent + Agile Delivery Team de las unidades anteriores) y responde una sola pregunta — **¿esto cumple lo que el spec prometió?** — contra tres pilares no negociables:

1. **Pruebas** — ¿pasan todas? ¿la cobertura alcanza el umbral acordado?
2. **Seguridad** — ¿cero vulnerabilidades críticas? ¿sin secretos en el código?
3. **Criterios** — ¿el código cumple cada Functional Requirement y edge case del `spec.md`, incluidos los casos de error?

El veredicto no lo decide el modelo: lo decide un **hook determinista** que lee números (`.claude/hooks/quality-gate.py`). El agente reúne evidencia honesta; el gate falla o aprueba sobre esa evidencia.

---

## Flujo de trabajo

```
Proyecto Spring Boot ya implementado (build.gradle, src/, specs/*/spec.md)
         │
         ▼
/quality:verify <ruta-del-proyecto>
         │
         ├── auditor ejecuta ./gradlew test jacocoTestReport  → pilar Pruebas
         ├── auditor delega en security-reviewer (Task)        → pilar Seguridad (Semgrep MCP)
         └── auditor cruza cada FR-xxx del spec.md con su test → pilar Criterios
         │
         ▼  ← quality-gate.py (hook PreToolUse, bloquea si algún pilar falla)
quality-output/verification.json   (solo se escribe si el gate aprueba)
         │
         ▼
/quality:generate-report <ruta-del-proyecto>
         │
         ▼
quality-output/report.html   (dashboard visual, misma regla del gate)
```

---

## Piezas del agente

| Pieza | Archivo | Rol |
|---|---|---|
| Constitución | `CLAUDE.md` | Los tres pilares, reglas de la casa ("el gate manda, no el modelo", "cero invención") |
| Skill | `.claude/skills/quality/SKILL.md` | Definition of Done, umbrales, formato de `verification.json` |
| Subagente auditor | `.claude/agents/auditor.md` | Orquesta los tres pilares; delega Seguridad en `security-reviewer` vía `Task` |
| Subagente security-reviewer | `.claude/agents/security-reviewer.md` | Usa el Semgrep MCP (`mcp__semgrep__semgrep_scan`) para escanear vulnerabilidades |
| Comandos | `.claude/commands/quality/verify.md`, `generate-report.md`, `review-api.md`, `review-architecture.md` | `/quality:verify`, `/quality:generate-report` y utilidades de revisión puntual |
| Gate | `.claude/hooks/quality-gate.py` | Hook `PreToolUse` sobre `Write\|Edit`; intercepta la escritura de `verification.json` y decide `exit 0` (aprobado) o `exit 2` (bloqueado) |
| Servidor MCP | `.mcp.json` | Registra el servidor `semgrep` (`semgrep mcp`, requiere `semgrep` instalado y `SEMGREP_APP_TOKEN` tipo **Agent (CI)**) |

---

## El gate (`quality-gate.py`)

Se dispara como hook `PreToolUse` en `Write|Edit`. Solo vigila un archivo: `verification.json`. Comprueba tres umbrales con números, no con opiniones:

```
1. PRUEBAS    -> passed == total  Y  coverage >= QUALITY_MIN_COVERAGE (def. 80)
2. SEGURIDAD  -> critical == 0    Y  secrets == 0
3. CRITERIOS  -> cada criterio con status == "cumple"
```

Si los tres pasan → `exit 0`, se permite la escritura (**APROBADO**). Si alguno falla → `exit 2`, la escritura se rechaza y el motivo por pilar va a stderr (**BLOQUEADO**). El archivo custodiado nunca queda a medias: o refleja la última corrida aprobada, o no cambia — la evidencia de una corrida bloqueada se documenta aparte (`verification-<fecha>-BLOQUEADO.json`), nunca sobrescribiendo el veredicto vigente.

---

<details>
<summary>📁 Estructura del repositorio</summary>

```
quality-agent-citassalud/
├── CLAUDE.md                        # Constitución del Quality Agent
├── .mcp.json                        # Servidor MCP de Semgrep
├── .claude/
│   ├── settings.json                # Registro de hooks y MCP servers habilitados
│   ├── agents/
│   │   ├── auditor.md               # Orquestador de los 3 pilares
│   │   └── security-reviewer.md     # Pilar de Seguridad vía Semgrep MCP
│   ├── commands/quality/            # verify · generate-report · review-api · review-architecture
│   ├── hooks/
│   │   └── quality-gate.py          # El gate determinista
│   └── skills/quality/
│       └── SKILL.md                 # Definition of Done y formatos
├── docs/images/                     # Evidencia visual (bloqueo, aprobado, reporte)
└── examples/
    └── citassalud-service/          # Servicio Spring Boot auditado (ver README propio)
        ├── specs/001-reserva-cita-online/spec.md
        ├── src/
        └── quality-output/
            ├── verification.json                 # Veredicto vigente: APROBADO
            ├── report.html                        # Reporte visual del veredicto vigente
            └── verification-*-BLOQUEADO.json      # Historial de corridas bloqueadas
```

</details>

---

<details>
<summary>📄 Artefactos generados</summary>

| Archivo | Comando | Contenido |
|---|---|---|
| `quality-output/verification.json` | `/quality:verify` | Evidencia de los 3 pilares: tests, cobertura, hallazgos Semgrep, cruce FR-xxx ↔ test — solo se escribe si el gate aprueba |
| `quality-output/verification-<fecha>-BLOQUEADO.json` | `/quality:verify` (cuando bloquea) | Evidencia completa de una corrida rechazada por el gate, preservada para que el equipo sepa qué corregir |
| `quality-output/report.html` | `/quality:generate-report` | Dashboard visual autocontenido, aplica la misma regla del gate ("el gate manda, no el modelo") |

</details>

---

<details>
<summary>📋 Reglas de la casa</summary>

| Regla | Descripción |
|---|---|
| **El gate manda, no el modelo** | El veredicto pasa/bloquea lo decide `quality-gate.py` leyendo números; el agente nunca declara "aprobado" por su cuenta |
| **Cero invención** | Cada hallazgo cita su fuente (JaCoCo, Semgrep, el test concreto) y el lugar exacto (archivo y línea); sin evidencia, el criterio es `desconocido`, nunca `cumple` |
| **Devolver es éxito** | Bloquear código que no cumple no es fallar — es el trabajo del agente |
| **No se toca el código auditado** | El agente verifica y devuelve instrucciones; no "arregla" el código del equipo por su cuenta |
| **Determinista donde importa** | Umbrales duros (cobertura, críticas, secretos, criterios) se comprueban en código; el juicio del modelo es solo para decidir si un test *realmente* cubre un criterio |

</details>

---

<details>
<summary>🚀 Uso rápido — cómo verificar un proyecto</summary>

**Requisitos previos:**
- Proyecto Spring Boot con Gradle, `specs/<feature>/spec.md` (Spec Kit)
- `semgrep` instalado y en el `PATH` (`pip install semgrep` o equivalente)
- Variable de entorno `SEMGREP_APP_TOKEN` con un token tipo **Agent (CI)** generado en [semgrep.dev](https://semgrep.dev) → Settings → Tokens

Dentro de Claude Code, con este repo como directorio de trabajo:

```
/quality:verify "<ruta-absoluta-del-proyecto-a-auditar>"
```

Si el gate aprueba, genera el reporte visual:

```
/quality:generate-report "<ruta-absoluta-del-proyecto-a-auditar>"
```

Los artefactos se escriben en `<proyecto>/quality-output/`.

</details>

---

## Caso de ejemplo: citassalud-service

`examples/citassalud-service/` es un servicio Spring Boot de reserva de citas médicas (arquitectura hexagonal, Gradle, JaCoCo, ArchUnit), verificado de punta a punta por este agente. Veredicto final:

| Pilar | Resultado |
|---|---|
| Pruebas | 32/32 pasan · cobertura global 98.19% · mínima por clase 86.67% |
| Seguridad | 0 críticas · 0 secretos (Semgrep MCP: 0 hallazgos automáticos) · 1 *high* documentado (IDOR, no bloqueante) |
| Criterios | 11/11 — FR-001 a FR-008 + 3 edge cases del spec, cada uno con test citado |

Incluye, como evidencia del ciclo bloqueo→corrección→aprobación, el hallazgo destacado por el propio auditor: **FR-008** (integridad de agenda) quedó probado con concurrencia real de 2 hilos (`ReservarCitaIntegrationTest.java`) forzando la condición de carrera sobre la misma franja horaria — no solo mockeada, exactamente el estándar que este agente exige para casos de carrera.
