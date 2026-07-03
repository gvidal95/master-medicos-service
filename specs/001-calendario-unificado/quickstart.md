# Quickstart: Calendario unificado en tiempo real

Guía para validar de punta a punta la funcionalidad US-01 una vez implementada.

## Prerrequisitos

- Java 25 y el wrapper de Gradle (`./gradlew`) del repositorio.
- Base de datos H2 embebida (por defecto, sin configuración adicional).
- Datos de prueba: se cargan automáticamente al levantar el servicio desde `src/main/resources/db/schema.sql` y `src/main/resources/db/data.sql` (al menos 2 médicos activos con especialidades distintas y turnos definidos para el día de la prueba, un médico inactivo, y al menos una Cita confirmada que ocupe uno de esos turnos). No se requiere ningún paso manual de carga de datos.

## Levantar el servicio

```bash
./gradlew bootRun
```

## Escenario 1 — Consultar disponibilidad de un médico en una fecha (US Story 1, FR-002/FR-003)

1. Obtener el id de un médico activo: `GET /api/v1/medicos`
2. Consultar su disponibilidad para hoy:
   `GET /api/v1/medicos/{medicoId}/disponibilidad?fecha=YYYY-MM-DD`
3. **Resultado esperado**: respuesta 200 con la lista completa de turnos del día, cada uno marcado `DISPONIBLE` u `OCUPADO` según corresponda (ver `contracts/openapi.yaml#DisponibilidadMedico`).

## Escenario 2 — Filtrar médicos por especialidad (US Story 2, FR-004/FR-005)

1. Obtener el id de una especialidad con médicos activos: `GET /api/v1/especialidades`
2. Listar médicos filtrando por esa especialidad:
   `GET /api/v1/medicos?especialidadId={especialidadId}`
3. **Resultado esperado**: solo se listan médicos activos que tienen esa especialidad asignada (ver `data-model.md#Médico`).

## Escenario 3 — Actualización en tiempo real (FR-006, SC-002)

1. Abrir el canal de eventos de un médico y fecha:
   `GET /api/v1/medicos/{medicoId}/disponibilidad/eventos?fecha=YYYY-MM-DD` (cliente SSE, p. ej. `curl -N`)
2. Desde otra sesión, provocar el cambio de estado de un turno de ese médico/fecha (por ejemplo, insertando/actualizando directamente una fila en la tabla `cita` vía consola H2, dado que la creación/confirmación de citas es una historia de usuario separada y fuera de alcance de esta funcionalidad).
3. **Resultado esperado**: dentro de los 5 segundos siguientes, el canal de eventos emite un `EventoDisponibilidad` con el nuevo estado del turno afectado, sin que el cliente original tenga que volver a pedir `disponibilidad`.

## Escenario 4 — Médico inactivo no aparece (FR-008)

1. Marcar un médico como inactivo (vía el mecanismo de gestión de médicos existente, fuera de alcance de esta funcionalidad).
2. Repetir `GET /api/v1/medicos` y `GET /api/v1/medicos?especialidadId=...` para su especialidad.
3. **Resultado esperado**: el médico inactivo no aparece en ninguna de las dos respuestas.

## Escenario 5 — Turnos de un consultorio inactivo no aparecen (FR-008)

1. Con los datos precargados, identificar un médico activo que tenga turnos asociados a un consultorio marcado `activo = false` en `data.sql`.
2. Consultar `GET /api/v1/medicos/{medicoId}/disponibilidad?fecha=...` para la fecha de esos turnos.
3. **Resultado esperado**: los turnos asociados al consultorio inactivo no aparecen en la respuesta, aunque el médico esté activo.

## Verificación de calidad

- Ejecutar `./gradlew check` — debe incluir la ejecución de las pruebas BDD (unitarias, integración, funcionales) y el reporte de cobertura JaCoCo, que debe cumplir los umbrales definidos en la constitución (>80% por clase, >=80% global).
