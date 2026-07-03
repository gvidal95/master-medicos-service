# Implementation Plan: Calendario unificado en tiempo real

**Branch**: `001-calendario-unificado` | **Date**: 2026-07-02 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-calendario-unificado/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command. See `.specify/templates/plan-template.md` for the execution workflow.

## Summary

Proveer un módulo de agenda (API backend) que exponga, para todos los médicos y consultorios activos, la disponibilidad de horarios de un médico en una fecha dada (disponible/ocupado) y permita filtrar médicos por especialidad, con propagación de cambios de disponibilidad a los clientes conectados en un plazo máximo de 5 segundos (sin recarga manual). Se construye siguiendo Clean Architecture, contrato OpenAPI first, pruebas BDD en los tres niveles y cobertura JaCoCo >=80%, tal como exige la constitución del proyecto.

## Technical Context

**Language/Version**: Java 25 (Gradle toolchain), Spring Boot 4.1.0

**Primary Dependencies**: Spring Web MVC, Spring Data JPA, Lombok (ya presentes en `build.gradle`); se agregan: `openapi-generator-gradle-plugin` (generación de interfaces/DTOs desde el contrato OpenAPI, Principio IV), JaCoCo Gradle plugin (Principio V), Cucumber-JVM + JUnit 5 (BDD Given/When/Then, Principio II), y soporte de notificación en tiempo real vía Server-Sent Events (`spring-boot-starter-web` ya lo permite sin dependencia adicional; alternativa STOMP/WebSocket descartada, ver research.md)

**Storage**: H2 (desarrollo/pruebas) vía Spring Data JPA; el modelo relacional es compatible con motores productivos (PostgreSQL) sin cambios de código de dominio. El esquema (`schema.sql`) y los datos de prueba precargados (`data.sql`) para Médico, Especialidad, Consultorio y Turno viven en `src/main/resources/db/`, para que la base H2 se inicialice automáticamente con datos de ejemplo al levantar el servicio (ver research.md §5)

**Testing**: JUnit 5 (`junit-platform-launcher` ya presente) + Cucumber-JVM para escenarios Given/When/Then en los tres niveles (unitario, integración, funcional) exigidos por el Principio II

**Target Platform**: Servicio backend REST (Linux/contenedor), consumido por un cliente de agenda (fuera de alcance de este plan)

**Project Type**: Servicio web único (backend) estructurado internamente según Clean Architecture (no aplica el layout "frontend + backend" porque el frontend no es parte de este repositorio)

**Performance Goals**: Disponibilidad consultable en <10s desde apertura del módulo (SC-001); propagación de cambios de disponibilidad a clientes conectados en <=5s (SC-002)

**Constraints**: Cobertura de pruebas JaCoCo por clase >80% y global >=80% (Principio V); contrato OpenAPI 3.x debe existir y aprobarse antes de implementar (Principio IV); dependencias de dominio y casos de uso no MUST referenciar frameworks (Principio I)

**Scale/Scope**: 2 historias de usuario (P1: consulta de disponibilidad por médico/fecha; P2: filtro por especialidad); entidades de dominio: Médico, Especialidad, Consultorio, Turno, Cita

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Evaluación | Estado |
|-----------|------------|--------|
| I. Arquitectura Limpia | La estructura de paquetes propuesta separa `domain`, `application` (casos de uso + puertos), `adapters` (web, persistencia) e `infrastructure`, con la regla de dependencia hacia adentro. | PASS |
| II. BDD en 3 niveles | Se usará Cucumber-JVM con feature files Given/When/Then para pruebas unitarias (casos de uso con dobles), de integración (adaptador de persistencia real) y funcionales (API completa). | PASS |
| III. SOLID/YAGNI/DRY | Los casos de uso definidos (P1, P2) son los mínimos requeridos por el spec; no se agregan capacidades especulativas (p. ej. no se implementa creación/edición de médicos, fuera de alcance). | PASS |
| IV. API First / OpenAPI | Se define `contracts/openapi.yaml` antes de cualquier código de negocio; el código de controladores/DTOs se generará con `openapi-generator`. | PASS |
| V. Cobertura JaCoCo | Se agrega el plugin JaCoCo con umbrales 80%/80% al build; se documenta como parte de Project Structure. | PASS (pendiente de configurar en Fase de implementación) |

No se identifican violaciones que requieran justificación en Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-calendario-unificado/
├── plan.md              # This file (/speckit-plan command output)
├── research.md          # Phase 0 output (/speckit-plan command)
├── data-model.md        # Phase 1 output (/speckit-plan command)
├── quickstart.md        # Phase 1 output (/speckit-plan command)
├── contracts/           # Phase 1 output (/speckit-plan command)
│   └── openapi.yaml
└── tasks.md             # Phase 2 output (/speckit-tasks command - NOT created by /speckit-plan)
```

### Source Code (repository root)

```text
src/main/java/org/ups/medicos/
├── domain/
│   ├── medico/            # Entidad Medico, Especialidad (objetos de dominio puros)
│   ├── consultorio/        # Entidad Consultorio
│   └── agenda/              # Entidades Turno, Cita, reglas de disponibilidad
├── application/
│   ├── port/in/             # Casos de uso (interfaces): ConsultarDisponibilidadMedicoUseCase, ListarMedicosPorEspecialidadUseCase
│   ├── port/out/            # Puertos de salida: MedicoRepositoryPort, TurnoRepositoryPort, CitaRepositoryPort, DisponibilidadNotifierPort
│   └── service/              # Implementación de los casos de uso, orquestando entidades y puertos
├── adapters/
│   ├── in/web/                # Controladores generados/implementados desde el contrato OpenAPI, DTOs, mappers
│   ├── in/web/stream/          # Endpoint de notificación en tiempo real (SSE)
│   └── out/persistence/       # Entidades JPA, Spring Data repositories, adaptadores que implementan los puertos de salida
└── infrastructure/
    └── config/                # Configuración de Spring (beans, SSE emitters, OpenAPI docs)

src/main/resources/
├── application.yaml           # Configuración de Spring Boot (ya existente)
└── db/
    ├── schema.sql              # DDL de las tablas: especialidad, medico, medico_especialidad, consultorio, medico_consultorio, turno, cita
    └── data.sql                 # Datos de ejemplo precargados: especialidades, médicos activos/inactivo, consultorios, turnos y una cita confirmada, usados para desarrollo y para el quickstart

src/test/java/org/ups/medicos/
├── unit/                     # Pruebas unitarias BDD de casos de uso (dobles de los puertos)
├── integration/               # Pruebas de integración BDD de adaptadores (persistencia real vs. H2)
└── functional/                 # Pruebas funcionales BDD end-to-end sobre la API (Cucumber + MockMvc/RestAssured)

src/test/resources/features/    # Feature files Given/When/Then (Cucumber) para los 3 niveles
```

**Structure Decision**: Servicio único (Opción 1: Single project), ya que el repositorio `medicos-service` es exclusivamente el backend. Internamente se organiza en capas de Clean Architecture (`domain`, `application`, `adapters`, `infrastructure`) en lugar de la carpeta genérica `src/models|services|cli|lib` de la plantilla, para cumplir el Principio I de la constitución.

## Complexity Tracking

*No aplica: el Constitution Check no reportó violaciones que requieran justificación.*
