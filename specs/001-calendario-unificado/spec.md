# Feature Specification: Calendario unificado en tiempo real

**Feature Branch**: `001-calendario-unificado`

**Created**: 2026-07-02

**Status**: Draft

**Input**: User description: "US-01 · Calendario unificado en tiempo real · épica E-01 · 5 pts. Como recepcionista, quiero ver en un único calendario la disponibilidad de todos los médicos y consultorios en tiempo real, para agendar citas sin revisar varias fuentes ni llamar a colegas. Criterios de aceptación (Gherkin): Dado que la recepcionista abre el módulo de agenda, cuando selecciona un médico y una fecha, entonces el sistema muestra todos los horarios disponibles y ocupados de ese médico para ese día. Dado que hay más de un médico activo, cuando la recepcionista filtra por especialidad, entonces el calendario muestra únicamente los médicos de esa especialidad."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Consultar disponibilidad de un médico en una fecha (Priority: P1)

Como recepcionista, quiero seleccionar un médico y una fecha para ver de inmediato todos sus horarios disponibles y ocupados de ese día, de modo que pueda decidir si puedo agendar una cita sin tener que llamar al consultorio del médico o revisar otra fuente.

**Why this priority**: Es el flujo central de la funcionalidad: sin esta capacidad no existe un calendario unificado utilizable. Habilita directamente el objetivo de negocio de agendar citas sin revisar varias fuentes.

**Independent Test**: Puede probarse de forma aislada seleccionando un médico y una fecha en el módulo de agenda y verificando que se muestran correctamente los bloques de horario disponibles y ocupados de ese médico para ese día, sin depender de la funcionalidad de filtrado por especialidad.

**Acceptance Scenarios**:

1. **Given** la recepcionista abre el módulo de agenda, **When** selecciona un médico y una fecha, **Then** el sistema muestra todos los horarios disponibles y ocupados de ese médico para ese día.
2. **Given** un médico no tiene citas agendadas en la fecha seleccionada, **When** la recepcionista consulta su disponibilidad, **Then** el sistema muestra todos los horarios del día como disponibles.
3. **Given** un médico tiene su jornada completamente ocupada en la fecha seleccionada, **When** la recepcionista consulta su disponibilidad, **Then** el sistema muestra todos los horarios del día como ocupados y no permite seleccionar ninguno para agendar.
4. **Given** la recepcionista ya está viendo la disponibilidad de un médico en una fecha, **When** otra cita se agenda o cancela para ese médico y fecha por otro usuario, **Then** el calendario refleja el cambio de disponibilidad sin que la recepcionista deba refrescar manualmente la página.
5. **Given** la recepcionista selecciona una fecha pasada, **When** consulta la disponibilidad de un médico para esa fecha, **Then** el sistema muestra los horarios de ese día con su estado histórico (disponible u ocupado), de la misma manera que para cualquier otra fecha.

---

### User Story 2 - Filtrar médicos por especialidad (Priority: P2)

Como recepcionista, quiero filtrar el calendario por especialidad médica, de modo que al agendar una cita para un paciente que necesita una especialidad concreta pueda ver únicamente los médicos relevantes sin tener que revisar manualmente la lista completa de médicos activos.

**Why this priority**: Mejora significativamente la eficiencia de uso del calendario unificado, especialmente cuando hay muchos médicos activos, pero el calendario ya entrega valor sin el filtro (la recepcionista podría revisar médico por médico).

**Independent Test**: Puede probarse de forma aislada seleccionando una especialidad en el filtro y verificando que el calendario muestra únicamente los médicos activos de esa especialidad, usando un conjunto de médicos con especialidades ya asignadas.

**Acceptance Scenarios**:

1. **Given** hay más de un médico activo, **When** la recepcionista filtra por especialidad, **Then** el calendario muestra únicamente los médicos de esa especialidad.
2. **Given** ninguna especialidad tiene médicos activos asignados, **When** la recepcionista filtra por esa especialidad, **Then** el sistema muestra un mensaje indicando que no hay médicos disponibles para esa especialidad.
3. **Given** la recepcionista tiene un filtro de especialidad aplicado, **When** limpia el filtro, **Then** el calendario vuelve a mostrar todos los médicos activos de todas las especialidades.

---

### Edge Cases

- ¿Qué sucede cuando el médico seleccionado no tiene ninguna consulta u horario configurado para la fecha elegida (por ejemplo, día no laborable o médico inactivo ese día)?
- ¿Cómo se comporta el sistema si dos recepcionistas intentan agendar el mismo horario del mismo médico casi simultáneamente? → Fuera de alcance de esta funcionalidad: la creación/confirmación de una Cita (y su manejo de conflicto) pertenece a la historia de usuario separada mencionada en Assumptions; esta funcionalidad solo garantiza que ambas recepcionistas ven el mismo estado de disponibilidad actualizado en tiempo real (FR-006), no que la escritura concurrente esté resuelta aquí.
- ¿Qué ve la recepcionista si selecciona una fecha pasada? → Ver FR-007: se muestra igual que cualquier otra fecha, en modo de solo consulta.
- ¿Qué ocurre si un médico está asociado a más de una especialidad o a más de un consultorio?
- ¿Cómo se refleja en el calendario un médico que es dado de baja (inactivo) mientras la recepcionista lo tiene actualmente visible? → Ver Assumptions: no se propaga por el canal de eventos en tiempo real; se refleja en la siguiente consulta.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST proveer un único módulo de agenda donde la recepcionista pueda consultar la disponibilidad de todos los médicos y consultorios activos, sin necesidad de consultar otras fuentes.
- **FR-002**: El sistema MUST permitir a la recepcionista seleccionar un médico específico y una fecha específica.
- **FR-003**: Al seleccionar un médico y una fecha, el sistema MUST mostrar todos los horarios de ese día, indicando claramente cuáles están disponibles y cuáles están ocupados.
- **FR-004**: El sistema MUST permitir a la recepcionista filtrar la lista de médicos mostrados por especialidad médica.
- **FR-005**: Cuando se aplica un filtro de especialidad, el sistema MUST mostrar únicamente los médicos activos que pertenecen a esa especialidad.
- **FR-006**: El sistema MUST reflejar cambios de disponibilidad (nuevas citas agendadas, canceladas o modificadas) en el calendario en tiempo real, sin requerir que la recepcionista recargue manualmente la vista.
- **FR-007**: El sistema MUST permitir consultar la disponibilidad de fechas pasadas de la misma manera que fechas futuras o presentes, sin restricciones adicionales, dado que esta funcionalidad es de solo consulta y no de agendamiento.
- **FR-008**: El sistema MUST mostrar únicamente médicos y consultorios activos en el calendario unificado. El sistema MUST NOT mostrar médicos inactivos o dados de baja, ni turnos asociados a consultorios inactivos, en la vista de disponibilidad.
- **FR-009**: El sistema MUST indicar visualmente el consultorio asociado a cada horario mostrado, además del médico.

### Key Entities

- **Médico**: Profesional de la salud que atiende citas; tiene atributos como nombre, una o más especialidades, estado (activo/inactivo) y consultorio(s) asociado(s).
- **Especialidad**: Categoría médica (por ejemplo, pediatría, cardiología) usada para agrupar y filtrar médicos.
- **Consultorio**: Espacio físico donde se atiende una cita; asociado a uno o más médicos y a un horario de disponibilidad.
- **Horario/Turno**: Bloque de tiempo dentro de un día para un médico específico, con estado de disponible u ocupado.
- **Cita**: Reserva de un horario específico de un médico para un paciente, que determina si ese horario aparece como ocupado.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: La recepcionista puede determinar la disponibilidad de un médico en una fecha dada en menos de 10 segundos desde que abre el módulo de agenda. Nota de verificación: el cliente de agenda que abre el módulo está fuera del alcance de este servicio backend (ver Technical Context en plan.md); desde este repositorio se valida como proxy que `GET /medicos/{medicoId}/disponibilidad` responde con margen holgado respecto de ese presupuesto (ver Phase 5 Polish en tasks.md), quedando la medición end-to-end real a cargo del cliente fuera de alcance.
- **SC-002**: El calendario refleja cambios de disponibilidad realizados por otro usuario en un plazo máximo de 5 segundos, sin recarga manual de la página.
- **SC-003**: El 100% de los médicos y consultorios activos son visibles y consultables desde el único módulo de agenda, eliminando la necesidad de consultar fuentes adicionales.
- **SC-004**: Al filtrar por especialidad, el calendario muestra exclusivamente médicos de esa especialidad en el 100% de los casos verificados.

## Assumptions

- Los médicos, especialidades y consultorios ya existen como datos maestros gestionados en otra parte del sistema; esta funcionalidad únicamente los consulta y visualiza, no los crea ni edita.
- "Tiempo real" se interpreta como una actualización de la vista sin necesidad de recarga manual por parte de la recepcionista, con una latencia aceptable de pocos segundos.
- El canal de eventos en tiempo real (FR-006) solo notifica cambios de estado de Turno (DISPONIBLE/OCUPADO); no incluye eventos de cambio de estado de Médico (activo/inactivo). Si un médico es dado de baja mientras la recepcionista lo tiene visible, el cambio se reflejará recién en la siguiente consulta que haga (nueva selección de médico/fecha o re-filtrado por especialidad), no de forma instantánea.
- La zona horaria y jornada laboral estándar utilizada para calcular los horarios disponibles es la configurada a nivel de consultorio o del sistema.
- Un médico puede tener una o más especialidades y puede atender en uno o más consultorios.
- El acceso al módulo de agenda está restringido a usuarios con rol de recepcionista u otro rol administrativo equivalente; la gestión de permisos detallada está fuera del alcance de esta funcionalidad.
- Esta funcionalidad cubre la consulta y visualización de disponibilidad; el flujo de creación/confirmación de una cita en sí puede ser objeto de una historia de usuario relacionada pero separada.
