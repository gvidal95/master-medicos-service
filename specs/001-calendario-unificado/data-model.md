# Data Model: Calendario unificado en tiempo real

## Especialidad

Representa una categoría médica usada para agrupar y filtrar médicos.

| Campo | Tipo | Notas |
|-------|------|-------|
| id | identificador único | |
| nombre | texto | Único, no vacío (p. ej. "Pediatría") |

## Médico

Profesional de la salud que atiende citas.

| Campo | Tipo | Notas |
|-------|------|-------|
| id | identificador único | |
| nombre | texto | No vacío |
| especialidades | lista de Especialidad | Un médico MUST tener al menos una especialidad |
| consultorios | lista de Consultorio | Un médico puede atender en uno o más consultorios |
| activo | booleano | Solo los médicos activos MUST aparecer en el calendario unificado (FR-008) |

**Reglas de validación**:
- Un médico inactivo (`activo = false`) no MUST retornarse en las consultas de disponibilidad ni en el filtro por especialidad.

## Consultorio

Espacio físico donde se atiende una cita.

| Campo | Tipo | Notas |
|-------|------|-------|
| id | identificador único | |
| nombre | texto | No vacío |
| activo | booleano | Solo consultorios activos MUST considerarse (FR-008) |

**Reglas de validación**:
- Un turno cuyo Consultorio asociado esté inactivo (`activo = false`) no MUST retornarse en las consultas de disponibilidad, aun si el médico del turno está activo.

## Turno

Bloque de tiempo dentro de un día para un médico específico.

| Campo | Tipo | Notas |
|-------|------|-------|
| id | identificador único | |
| medicoId | referencia a Médico | |
| consultorioId | referencia a Consultorio | Consultorio donde se atiende ese turno (FR-009) |
| fecha | fecha | Fecha calendario del turno |
| horaInicio | hora | |
| horaFin | hora | |
| estado | enum: DISPONIBLE, OCUPADO | Derivado de si tiene una Cita activa asociada |

**Reglas de validación**:
- `horaInicio` MUST ser anterior a `horaFin`.
- Un turno solo puede tener una Cita activa asociada a la vez (restricción de unicidad médico+turno a nivel de base de datos, ver `schema.sql`; la prevención activa de doble reserva en el flujo de confirmación queda fuera de alcance de esta funcionalidad, ver Assumptions en spec.md).

**Transiciones de estado**:
- `DISPONIBLE → OCUPADO`: al confirmarse una Cita sobre ese turno.
- `OCUPADO → DISPONIBLE`: al cancelarse la Cita asociada a ese turno.

## Cita

Reserva de un Turno específico de un Médico para un paciente.

| Campo | Tipo | Notas |
|-------|------|-------|
| id | identificador único | |
| turnoId | referencia a Turno | Único mientras la cita esté activa (evita doble reserva) |
| estado | enum: CONFIRMADA, CANCELADA | |
| creadaEn | fecha-hora | Usada para ordenar/auditar cambios propagados en tiempo real |

## Relaciones

```
Especialidad 1───N Médico
Médico       N───N Consultorio
Médico       1───N Turno
Consultorio  1───N Turno
Turno        1───0..1 Cita (activa)
```

## Notas de alcance

- La creación/edición de Médico, Especialidad y Consultorio se asume gestionada por otra funcionalidad (ver Assumptions en spec.md); este modelo describe el estado de lectura necesario para el calendario unificado.
- La creación de una Cita en sí (flujo de agendamiento) puede pertenecer a una historia de usuario relacionada pero separada; este modelo incluye la entidad Cita únicamente porque determina el estado DISPONIBLE/OCUPADO de un Turno.
