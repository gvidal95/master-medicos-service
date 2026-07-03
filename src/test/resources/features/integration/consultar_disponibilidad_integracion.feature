# language: es
Característica: Persistencia de Turno y Cita para la disponibilidad de un médico
  Como sistema
  Quiero leer los turnos y consultorios reales desde la base de datos
  Para que la disponibilidad consultada refleje el estado persistido

  Escenario: Los turnos precargados de un médico activo se leen desde la base de datos
    Cuando se consulta en la base de datos la disponibilidad del médico "med-1" para hoy
    Entonces la respuesta incluye el turno "turno-1" en estado "DISPONIBLE"
    Y la respuesta incluye el turno "turno-2" en estado "OCUPADO"
    Y la respuesta no incluye el turno "turno-3"

  Escenario: Un médico inactivo no tiene disponibilidad consultable en base de datos
    Cuando se intenta consultar en la base de datos la disponibilidad del médico "med-3" para hoy
    Entonces la consulta en base de datos se rechaza por médico no encontrado
