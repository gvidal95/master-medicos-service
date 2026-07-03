# Tasks: Calendario unificado en tiempo real

**Input**: Design documents from `/specs/001-calendario-unificado/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md

**Tests**: Incluidas y obligatorias. La constitución del proyecto (Principios II y V) exige escenarios BDD Given/When/Then en los tres niveles (unitario, integración, funcional) y una puerta de cobertura JaCoCo (>80% por clase, >=80% global), por lo que las tareas de test no son opcionales en esta funcionalidad.

**Organization**: Las tareas están agrupadas por historia de usuario (US1, US2) para permitir implementación y prueba independientes, siguiendo la estructura de Clean Architecture definida en `plan.md`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede ejecutarse en paralelo (archivos distintos, sin dependencias pendientes)
- **[Story]**: Historia de usuario a la que pertenece la tarea (US1, US2)
- Cada tarea incluye la ruta de archivo exacta

## Path Conventions

Proyecto único (Opción 1, ver `plan.md`): `src/main/java/org/ups/medicos/`, `src/main/resources/`, `src/test/java/org/ups/medicos/`, `src/test/resources/features/`.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Inicialización del proyecto y estructura base según `plan.md`

- [ ] T001 Crear el esqueleto de paquetes de Clean Architecture (`domain/medico`, `domain/consultorio`, `domain/agenda`, `application/port/in`, `application/port/out`, `application/service`, `adapters/in/web`, `adapters/in/web/stream`, `adapters/out/persistence`, `infrastructure/config`) bajo `src/main/java/org/ups/medicos/`
- [ ] T002 Agregar el plugin JaCoCo de Gradle a `build.gradle` con `jacocoTestCoverageVerification` (>80% por clase, >=80% global) ejecutado como parte de `check` (Principio V)
- [ ] T003 [P] Agregar `openapi-generator-gradle-plugin` a `build.gradle`, configurado para generar interfaces de controlador y modelos (generador `spring`) a partir de `specs/001-calendario-unificado/contracts/openapi.yaml` (Principio IV)
- [ ] T004 [P] Agregar dependencias de Cucumber-JVM (`io.cucumber:cucumber-java`, `io.cucumber:cucumber-junit-platform-engine`) a `build.gradle` e integrarlas con JUnit 5 Platform
- [ ] T005 [P] Crear el esqueleto de directorios de pruebas: `src/test/java/org/ups/medicos/unit/`, `src/test/java/org/ups/medicos/integration/`, `src/test/java/org/ups/medicos/functional/` y `src/test/resources/features/{unit,integration,functional}/`

**Checkpoint**: Estructura de proyecto y toolchain de calidad (JaCoCo, OpenAPI generator, Cucumber) listos.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Modelo de dominio, persistencia y datos base que ambas historias de usuario necesitan

**⚠️ CRITICAL**: Ninguna historia de usuario puede implementarse hasta completar esta fase

- [ ] T006 [P] Crear entidad de dominio `Especialidad` en `src/main/java/org/ups/medicos/domain/medico/Especialidad.java`
- [ ] T007 [P] Crear entidad de dominio `Medico` (nombre, especialidades, consultorios, activo) en `src/main/java/org/ups/medicos/domain/medico/Medico.java`
- [ ] T008 [P] Crear entidad de dominio `Consultorio` en `src/main/java/org/ups/medicos/domain/consultorio/Consultorio.java`
- [ ] T009 [P] Crear entidad de dominio `Turno` (con estado `DISPONIBLE`/`OCUPADO` y reglas de transición, ver `data-model.md`) en `src/main/java/org/ups/medicos/domain/agenda/Turno.java`
- [ ] T010 [P] Crear entidad de dominio `Cita` en `src/main/java/org/ups/medicos/domain/agenda/Cita.java`
- [ ] T011 Definir los puertos de salida `EspecialidadRepositoryPort`, `MedicoRepositoryPort`, `ConsultorioRepositoryPort`, `TurnoRepositoryPort`, `CitaRepositoryPort` en `src/main/java/org/ups/medicos/application/port/out/` (depende de T006-T010)
- [ ] T012 Crear entidades JPA y mappers dominio↔JPA (`EspecialidadJpaEntity`, `MedicoJpaEntity`, `ConsultorioJpaEntity`, `TurnoJpaEntity`, `CitaJpaEntity`) en `src/main/java/org/ups/medicos/adapters/out/persistence/` (depende de T006-T010, ya que los mappers requieren que las entidades de dominio estén definidas)
- [ ] T013 Crear los Spring Data repositories y los adaptadores que implementan los puertos de salida en `src/main/java/org/ups/medicos/adapters/out/persistence/` (depende de T011, T012)
- [ ] T014 Crear `src/main/resources/db/schema.sql` con las tablas `especialidad`, `medico`, `medico_especialidad`, `consultorio`, `medico_consultorio`, `turno`, `cita`, incluyendo la restricción única turno+cita activa como base para la futura historia de confirmación de citas (fuera de alcance de esta funcionalidad, ver Assumptions en spec.md)
- [ ] T015 Crear `src/main/resources/db/data.sql` con datos de ejemplo precargados: especialidades, médicos activos e inactivo, consultorios activos e inactivo (con turnos asociados a cada uno), turnos del día y una cita confirmada (depende de T014)
- [ ] T016 Configurar `src/main/resources/application.yaml` para inicialización automática de H2 con `schema.sql`/`data.sql` (depende de T014, T015)
- [ ] T017 Generar las interfaces de controlador y DTOs a partir de `specs/001-calendario-unificado/contracts/openapi.yaml` ejecutando el plugin `openapi-generator` (depende de T003)

**Checkpoint**: Dominio, persistencia y datos base listos — las historias de usuario pueden implementarse en paralelo.

---

## Phase 3: User Story 1 - Consultar disponibilidad de un médico en una fecha (Priority: P1) 🎯 MVP

**Goal**: La recepcionista selecciona un médico y una fecha y ve todos los horarios disponibles/ocupados de ese día, con actualización en tiempo real ante nuevas citas o cancelaciones (FR-002, FR-003, FR-006, FR-007, FR-008, FR-009).

**Independent Test**: Con datos precargados (`data.sql`), consultar `GET /medicos/{medicoId}/disponibilidad?fecha=...` y verificar que la respuesta distingue correctamente turnos `DISPONIBLE`/`OCUPADO`; abrir `GET /medicos/{medicoId}/disponibilidad/eventos` y confirmar que una cita nueva/cancelada emite un evento en <=5s (ver `quickstart.md`, Escenarios 1 y 3).

### Tests for User Story 1 ⚠️

> **NOTA: Escribir estas pruebas PRIMERO y verificar que fallan antes de implementar**

- [ ] T018 [P] [US1] Escenario BDD unitario Given/When/Then para `ConsultarDisponibilidadMedicoUseCase` (con puertos dobles) en `src/test/resources/features/unit/consultar_disponibilidad.feature` + step defs en `src/test/java/org/ups/medicos/unit/`
- [ ] T019 [P] [US1] Escenario BDD de integración del adaptador de persistencia de Turno/Cita contra H2 real en `src/test/resources/features/integration/consultar_disponibilidad_integracion.feature` + step defs en `src/test/java/org/ups/medicos/integration/`
- [ ] T020 [P] [US1] Escenario BDD funcional end-to-end sobre `GET /medicos/{medicoId}/disponibilidad` y el canal SSE de eventos en `src/test/resources/features/functional/consultar_disponibilidad_api.feature` + step defs en `src/test/java/org/ups/medicos/functional/`

### Implementation for User Story 1

- [ ] T021 [US1] Definir el puerto de entrada `ConsultarDisponibilidadMedicoUseCase` en `src/main/java/org/ups/medicos/application/port/in/`
- [ ] T022 [US1] Implementar el caso de uso en `src/main/java/org/ups/medicos/application/service/ConsultarDisponibilidadMedicoService.java` (depende de T021, T011)
- [ ] T023 [US1] Implementar el controlador `GET /medicos/{medicoId}/disponibilidad` en `src/main/java/org/ups/medicos/adapters/in/web/`, sin restringir por fecha pasada/futura (FR-007) (depende de T017, T022)
- [ ] T024 [US1] Definir el puerto `DisponibilidadNotifierPort` y su adaptador SSE (`SseEmitter`) para publicar `EventoDisponibilidad` en `src/main/java/org/ups/medicos/adapters/in/web/stream/`
- [ ] T025 [US1] Implementar el endpoint `GET /medicos/{medicoId}/disponibilidad/eventos` (SSE) en `src/main/java/org/ups/medicos/adapters/in/web/stream/` (depende de T024)
- [ ] T026 [US1] Publicar un evento de disponibilidad al confirmar/cancelar una Cita, enlazando el cambio de estado del Turno con `DisponibilidadNotifierPort` (depende de T022, T024)
- [ ] T027 [US1] Añadir validación de médico inactivo o inexistente → 404 en el controlador de disponibilidad, y excluir de la respuesta los turnos cuyo consultorio asociado tenga `activo = false` (FR-008)

> **Nota**: La tarea previamente numerada T028 (manejo de conflicto 409 ante doble reserva) se descartó de esta funcionalidad — el flujo de confirmación/cancelación de una Cita que la originaría no está en el contrato `openapi.yaml` de este feature y queda fuera de alcance según Assumptions en `spec.md` (ver historia de usuario relacionada pero separada). La restricción única en `schema.sql` (T014) se mantiene como base para esa futura historia.

**Checkpoint**: La User Story 1 es completamente funcional y comprobable de forma independiente.

---

## Phase 4: User Story 2 - Filtrar médicos por especialidad (Priority: P2)

**Goal**: La recepcionista filtra el calendario por especialidad y ve únicamente los médicos activos de esa especialidad (FR-004, FR-005, FR-008).

**Independent Test**: Consultar `GET /especialidades` y luego `GET /medicos?especialidadId=...` con los datos precargados, y verificar que solo aparecen médicos activos de esa especialidad (ver `quickstart.md`, Escenarios 2 y 4).

### Tests for User Story 2 ⚠️

> **NOTA: Escribir estas pruebas PRIMERO y verificar que fallan antes de implementar**

- [ ] T029 [P] [US2] Escenario BDD unitario Given/When/Then para `ListarMedicosPorEspecialidadUseCase` (con puertos dobles) en `src/test/resources/features/unit/listar_medicos_especialidad.feature` + step defs en `src/test/java/org/ups/medicos/unit/`
- [ ] T030 [P] [US2] Escenario BDD de integración del adaptador de persistencia de Médico/Especialidad contra H2 real en `src/test/resources/features/integration/listar_medicos_integracion.feature` + step defs en `src/test/java/org/ups/medicos/integration/`
- [ ] T031 [P] [US2] Escenario BDD funcional end-to-end sobre `GET /especialidades` y `GET /medicos?especialidadId=` en `src/test/resources/features/functional/listar_medicos_api.feature` + step defs en `src/test/java/org/ups/medicos/functional/`

### Implementation for User Story 2

- [ ] T032 [US2] Definir el puerto de entrada `ListarMedicosPorEspecialidadUseCase` en `src/main/java/org/ups/medicos/application/port/in/`
- [ ] T033 [US2] Implementar el caso de uso en `src/main/java/org/ups/medicos/application/service/ListarMedicosPorEspecialidadService.java` (depende de T032, T011)
- [ ] T034 [US2] Implementar el controlador `GET /especialidades` en `src/main/java/org/ups/medicos/adapters/in/web/` (depende de T017)
- [ ] T035 [US2] Implementar el controlador `GET /medicos?especialidadId=` en `src/main/java/org/ups/medicos/adapters/in/web/` (depende de T017, T033)
- [ ] T036 [US2] Asegurar que médicos inactivos se excluyen del listado y que una especialidad sin médicos activos retorna una lista vacía manejable por el cliente (FR-005, FR-008)

**Checkpoint**: Las User Stories 1 y 2 funcionan de forma independiente y en conjunto.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Validación final y cumplimiento de las puertas de calidad de la constitución

- [ ] T037 [P] Ejecutar y validar manualmente los 5 escenarios de `specs/001-calendario-unificado/quickstart.md`, incluyendo una medición informal del tiempo de respuesta de `GET /medicos/{medicoId}/disponibilidad` como proxy backend de SC-001 (el cliente de agenda que abre el módulo queda fuera de alcance de este servicio)
- [ ] T038 Ejecutar `./gradlew check` y ajustar pruebas hasta cumplir los umbrales de JaCoCo (>80% por clase, >=80% global — Principio V)
- [ ] T039 [P] Revisar que el contrato `contracts/openapi.yaml` siga siendo la fuente de verdad exacta de los endpoints implementados (Principio IV)
- [ ] T040 [P] Revisión final de cumplimiento SOLID/YAGNI/DRY y de la regla de dependencia de Clean Architecture (Principios I y III)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — puede iniciar de inmediato
- **Foundational (Phase 2)**: Depende de Setup — bloquea ambas historias de usuario
- **User Story 1 (Phase 3)**: Depende de Foundational — sin dependencias de US2
- **User Story 2 (Phase 4)**: Depende de Foundational — sin dependencias de US1 (comparte solo las entidades base ya creadas en Foundational)
- **Polish (Phase 5)**: Depende de que las historias que se quieran entregar estén completas

### Within Each User Story

- Los tests (T018-T020, T029-T031) MUST escribirse y fallar antes de la implementación correspondiente
- Puertos de entrada antes que servicios (casos de uso)
- Casos de uso antes que controladores
- Implementación central antes que integración con notificación en tiempo real (US1)

### Parallel Opportunities

- T003, T004, T005 (Setup) en paralelo
- T006-T010 (entidades de dominio, Foundational) en paralelo
- T012 (entidades JPA y mappers) se inicia una vez completadas T006-T010, no en paralelo con ellas, ya que los mappers dependen de la forma final de las entidades de dominio
- Una vez completada Foundational, US1 (Phase 3) y US2 (Phase 4) pueden implementarse en paralelo por distintos desarrolladores
- Dentro de cada historia, las tareas de test marcadas [P] (T018-T020, T029-T031) en paralelo
- T037, T039, T040 (Polish) en paralelo

---

## Parallel Example: User Story 1

```bash
# Lanzar en paralelo las pruebas BDD de la User Story 1:
Task: "Escenario BDD unitario para ConsultarDisponibilidadMedicoUseCase en src/test/resources/features/unit/consultar_disponibilidad.feature"
Task: "Escenario BDD de integración de Turno/Cita en src/test/resources/features/integration/consultar_disponibilidad_integracion.feature"
Task: "Escenario BDD funcional sobre GET /medicos/{medicoId}/disponibilidad en src/test/resources/features/functional/consultar_disponibilidad_api.feature"
```

## Parallel Example: Foundational

```bash
# Lanzar en paralelo la creación de entidades de dominio:
Task: "Crear entidad Especialidad en src/main/java/org/ups/medicos/domain/medico/Especialidad.java"
Task: "Crear entidad Medico en src/main/java/org/ups/medicos/domain/medico/Medico.java"
Task: "Crear entidad Consultorio en src/main/java/org/ups/medicos/domain/consultorio/Consultorio.java"
Task: "Crear entidad Turno en src/main/java/org/ups/medicos/domain/agenda/Turno.java"
Task: "Crear entidad Cita en src/main/java/org/ups/medicos/domain/agenda/Cita.java"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational (CRÍTICO — bloquea ambas historias)
3. Completar Phase 3: User Story 1
4. **DETENER Y VALIDAR**: probar la User Story 1 de forma independiente (Escenarios 1 y 3 de `quickstart.md`)
5. Desplegar/demostrar si está listo (5 pts de la historia US-01 quedan cubiertos con P1; el filtro por especialidad es una mejora incremental P2)

### Incremental Delivery

1. Completar Setup + Foundational → base lista
2. Agregar User Story 1 → probar de forma independiente → demo (MVP)
3. Agregar User Story 2 → probar de forma independiente → demo
4. Cada historia agrega valor sin romper la anterior

### Parallel Team Strategy

Con más de un desarrollador:

1. El equipo completa Setup + Foundational en conjunto
2. Una vez lista Foundational:
   - Desarrollador A: User Story 1 (consulta de disponibilidad + tiempo real)
   - Desarrollador B: User Story 2 (filtro por especialidad)
3. Ambas historias se integran de forma independiente sobre la base común

---

## Notes

- [P] = archivos distintos, sin dependencias pendientes
- [Story] mapea cada tarea a su historia de usuario para trazabilidad
- Los tests deben escribirse y fallar antes de implementar (BDD, Principio II)
- Confirmar en cada checkpoint que la historia correspondiente es funcional de forma independiente antes de avanzar
- Evitar: tareas vagas, conflictos de mismo archivo entre tareas [P], dependencias cruzadas entre historias que rompan su independencia
