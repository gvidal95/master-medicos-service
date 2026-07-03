# Research: Calendario unificado en tiempo real

## 1. Mecanismo de actualización en tiempo real

**Decision**: Usar Server-Sent Events (SSE) mediante `SseEmitter` de Spring Web MVC para notificar cambios de disponibilidad a los clientes que estén visualizando el calendario de un médico/fecha.

**Rationale**: El flujo es unidireccional (servidor → cliente): el cliente necesita enterarse de nuevas citas/cancelaciones, no enviar datos en tiempo real hacia el servidor por ese canal. SSE es nativo de Spring MVC (no requiere dependencias adicionales), funciona sobre HTTP estándar y es suficiente para cumplir SC-002 (propagación en <=5s). Se evita la complejidad operativa de un canal bidireccional.

**Alternatives considered**:
- **WebSocket/STOMP**: Más flexible (bidireccional) pero agrega complejidad de gestión de sesiones/sub-protocolo no requerida por esta funcionalidad; se descarta por YAGNI (Principio III).
- **Polling corto desde el cliente**: Más simple de implementar en el backend, pero introduce latencia variable y carga innecesaria de peticiones repetidas; no garantiza de forma natural el objetivo de <=5s sin ajustar frecuencia agresivamente.

## 2. Generación de código desde el contrato OpenAPI

**Decision**: Usar `org.openapi.generator` (Gradle plugin `openapi-generator-gradle-plugin`) para generar las interfaces de controlador y los modelos/DTOs (`spring` generator) a partir de `contracts/openapi.yaml`, tal como exige el Principio IV de la constitución.

**Rationale**: Evita divergencia entre el contrato y el código, y automatiza la generación de DTOs y firmas de controlador reutilizando el generador ya mandatado por la constitución.

**Alternatives considered**:
- **Escribir DTOs/controladores manualmente**: Descartado explícitamente por el Principio IV ("evitando la escritura manual de artefactos que dupliquen lo ya definido en el contrato").

## 3. Cobertura de pruebas (JaCoCo)

**Decision**: Agregar el plugin `jacoco` de Gradle al `build.gradle`, con `jacocoTestCoverageVerification` configurado con umbrales `>0.80` por clase y `>=0.80` global, ejecutado como parte de `check`.

**Rationale**: Cumple el Principio V de forma automatizada y auditable en cada build.

**Alternatives considered**:
- **Verificación manual/reportes sin gate automatizado**: Descartada porque la constitución exige que el umbral sea una puerta de calidad objetiva antes de fusionar a la rama principal.

## 4. Framework BDD

**Decision**: Usar Cucumber-JVM (`io.cucumber:cucumber-java`, `io.cucumber:cucumber-junit-platform-engine`) integrado con JUnit 5 Platform (ya presente vía `junit-platform-launcher`), con feature files Given/When/Then en `src/test/resources/features/`, organizados por nivel (unit, integration, functional).

**Rationale**: Es el estándar de facto para BDD en el ecosistema Java/Spring y se integra de forma nativa con JUnit 5, que el proyecto ya usa.

**Alternatives considered**:
- **JUnit 5 puro con nombres de test estilo Given/When/Then (sin Cucumber)**: Más simple de configurar, pero no produce especificaciones ejecutables en lenguaje natural legibles por stakeholders no técnicos, que es el objetivo explícito del Principio II.

## 5. Concurrencia y prevención de doble reserva (FR-007)

**Decision**: La verificación de disponibilidad y la confirmación de una cita se resuelven a nivel de caso de uso con una restricción única (unique constraint) en la base de datos sobre (médico, turno) para el estado "ocupado", de modo que una segunda escritura concurrente falle y sea traducida a un error de conflicto por el adaptador web.

**Rationale**: Garantiza consistencia incluso ante condiciones de carrera entre dos recepcionistas, sin requerir bloqueo pesimista distribuido.

**Alternatives considered**:
- **Solo validación en el caso de uso antes de guardar (check-then-act) sin restricción en base de datos**: Insuficiente porque no cierra la ventana de condición de carrera entre la verificación y la escritura.

## 6. Esquema y datos precargados en `src/main/resources`

**Decision**: Definir el esquema relacional en `src/main/resources/db/schema.sql` y un conjunto de datos de ejemplo en `src/main/resources/db/data.sql` (especialidades, médicos activos e inactivos, consultorios, turnos del día y al menos una cita confirmada), aprovechando la inicialización automática de Spring Boot (`spring.sql.init.mode` sobre H2) para que la base de datos quede lista con datos de prueba apenas se levanta el servicio, sin pasos manuales adicionales.

**Rationale**: El proyecto ya usa H2 embebido (ver `build.gradle`) y no tiene aún una herramienta de migraciones versionadas (p. ej. Flyway/Liquibase); usar los scripts `schema.sql`/`data.sql` estándar de Spring Boot es el mecanismo más simple y nativo para tener un esquema y datos de ejemplo reproducibles, y es suficiente para validar los escenarios de `quickstart.md` (consultar disponibilidad, filtrar por especialidad, ver médicos inactivos excluidos) sin depender de que la funcionalidad de gestión de médicos (fuera de alcance) exista todavía.

**Alternatives considered**:
- **Herramienta de migraciones (Flyway/Liquibase)**: Aporta versionado histórico de cambios de esquema, pero agrega una dependencia y complejidad no solicitada por esta funcionalidad ni exigida por la constitución; se descarta por YAGNI (Principio III) y puede reconsiderarse más adelante si el proyecto lo requiere de forma transversal.
- **Poblar datos únicamente vía código (`CommandLineRunner`/seeders Java)**: Mezcla lógica de arranque con datos de prueba y es menos legible que SQL declarativo para revisar el esquema y los datos de un vistazo.

## Resumen

Todos los aspectos marcados como "NEEDS CLARIFICATION" en el Technical Context inicial han sido resueltos. No quedan incógnitas pendientes para pasar a la Fase 1.
