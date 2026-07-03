# language: es
Característica: API de calendario unificado - disponibilidad de un médico
  Como recepcionista
  Quiero consultar la disponibilidad de un médico por HTTP
  Y recibir actualizaciones en tiempo real
  Para gestionar el calendario sin recargar manualmente

  Escenario: Consultar la disponibilidad de un médico activo
    Cuando la recepcionista consulta GET /medicos/med-1/disponibilidad para hoy
    Entonces la API responde 200
    Y el cuerpo de la respuesta incluye el turno "turno-1" en estado "DISPONIBLE"
    Y el cuerpo de la respuesta incluye el turno "turno-2" en estado "OCUPADO"
    Y el turno "turno-1" de la respuesta indica el consultorio "cons-1"

  Escenario: Consultar la disponibilidad de un médico inexistente
    Cuando la recepcionista consulta GET /medicos/no-existe/disponibilidad para hoy
    Entonces la API responde 404

  Escenario: Consultar la disponibilidad de un médico activo en una fecha pasada
    Cuando la recepcionista consulta GET /medicos/med-1/disponibilidad para una fecha pasada
    Entonces la API responde 200

  Escenario: Consultar la disponibilidad de un médico activo sin turnos configurados para la fecha
    Cuando la recepcionista consulta GET /medicos/med-2/disponibilidad para una fecha futura sin turnos
    Entonces la API responde 200
    Y el cuerpo de la respuesta no incluye ningún turno

  Escenario: Un cambio de estado de un turno se propaga por el canal de eventos en tiempo real
    Dado que la recepcionista está suscrita a GET /medicos/med-1/disponibilidad/eventos para hoy
    Cuando el turno "turno-2" cambia a estado "DISPONIBLE" en la base de datos
    Entonces el canal de eventos emite en menos de 5 segundos un evento del turno "turno-2" con estado "DISPONIBLE"

  Escenario: Dos recepcionistas conectadas simultáneamente ven el mismo cambio de disponibilidad en tiempo real
    Dado que dos recepcionistas están suscritas simultáneamente a GET /medicos/med-1/disponibilidad/eventos para hoy
    Cuando el turno "turno-1" cambia a estado "OCUPADO" en la base de datos
    Entonces ambas recepcionistas reciben en menos de 5 segundos un evento del turno "turno-1" con estado "OCUPADO"
