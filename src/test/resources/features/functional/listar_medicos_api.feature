# language: es
Característica: API de calendario unificado - filtro por especialidad
  Como recepcionista
  Quiero listar especialidades y médicos por HTTP
  Para filtrar el calendario por especialidad

  Escenario: Listar todas las especialidades
    Cuando la recepcionista consulta GET /especialidades
    Entonces la API de especialidades responde 200
    Y el cuerpo incluye la especialidad "Pediatría"

  Escenario: Listar médicos activos filtrados por especialidad
    Cuando la recepcionista consulta GET /medicos filtrando por la especialidad "esp-1"
    Entonces la API de especialidades responde 200
    Y el cuerpo de médicos incluye al médico "med-1"
    Y el cuerpo de médicos no incluye al médico "med-3"
