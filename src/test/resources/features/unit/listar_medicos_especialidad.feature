# language: es
Característica: Filtrar médicos por especialidad
  Como recepcionista
  Quiero listar los médicos activos filtrados por especialidad
  Para encontrar rápidamente al médico adecuado

  Escenario: Se listan solo los médicos activos de la especialidad indicada
    Dado que existen médicos activos de la especialidad "esp-1"
    Cuando se listan los médicos filtrando por la especialidad "esp-1"
    Entonces la respuesta incluye 2 médicos

  Escenario: Sin filtro de especialidad se listan todos los médicos activos
    Dado que existen médicos activos en el sistema
    Cuando se listan los médicos sin filtro de especialidad
    Entonces la respuesta incluye 3 médicos

  Escenario: Una especialidad sin médicos activos retorna una lista vacía
    Dado que la especialidad "esp-9" no tiene médicos activos
    Cuando se listan los médicos filtrando por la especialidad "esp-9"
    Entonces la respuesta es una lista vacía
