# language: es
Característica: Consultar disponibilidad de un médico en una fecha
  Como recepcionista
  Quiero consultar los turnos de un médico en una fecha
  Para saber cuáles están disponibles y cuáles ocupados

  Escenario: El médico activo tiene turnos disponibles y ocupados
    Dado un médico activo "med-1" con especialidad "Pediatría"
    Y el médico tiene un turno "turno-1" en el consultorio activo "cons-1" en estado "DISPONIBLE"
    Y el médico tiene un turno "turno-2" en el consultorio activo "cons-1" en estado "OCUPADO"
    Cuando se consulta la disponibilidad del médico "med-1" para la fecha "2026-07-03"
    Entonces la respuesta incluye 2 turnos
    Y el turno "turno-1" tiene estado "DISPONIBLE"
    Y el turno "turno-2" tiene estado "OCUPADO"

  Escenario: Los turnos de un consultorio inactivo no se incluyen
    Dado un médico activo "med-1" con especialidad "Pediatría"
    Y el médico tiene un turno "turno-3" en el consultorio inactivo "cons-3" en estado "DISPONIBLE"
    Cuando se consulta la disponibilidad del médico "med-1" para la fecha "2026-07-03"
    Entonces la respuesta incluye 0 turnos

  Escenario: Un médico inexistente o inactivo no tiene disponibilidad consultable
    Dado que no existe un médico activo con id "med-x"
    Cuando se consulta la disponibilidad del médico "med-x" para la fecha "2026-07-03"
    Entonces se rechaza la consulta por médico no encontrado

  Escenario: Un médico activo sin turnos configurados para la fecha no tiene disponibilidad que mostrar
    Dado un médico activo "med-1" con especialidad "Pediatría"
    Cuando se consulta la disponibilidad del médico "med-1" para la fecha "2026-07-03"
    Entonces la respuesta incluye 0 turnos

  Escenario: Se puede consultar la disponibilidad de una fecha pasada sin restricciones
    Dado un médico activo "med-1" con especialidad "Pediatría"
    Y el médico tiene un turno "turno-1" en el consultorio activo "cons-1" en estado "DISPONIBLE"
    Cuando se consulta la disponibilidad del médico "med-1" para una fecha pasada
    Entonces la consulta no se rechaza
    Y la respuesta incluye 1 turnos
