# language: es
Característica: Persistencia de Médico y Especialidad para el filtro por especialidad
  Como sistema
  Quiero leer los médicos y especialidades reales desde la base de datos
  Para que el filtro por especialidad refleje el estado persistido

  Escenario: Solo los médicos activos de la especialidad se leen desde la base de datos
    Cuando se listan en la base de datos los médicos de la especialidad "esp-1"
    Entonces la respuesta de base de datos incluye al médico "med-1"
    Y la respuesta de base de datos no incluye al médico "med-3"

  Escenario: Todos los médicos activos se leen desde la base de datos sin filtro
    Cuando se listan en la base de datos todos los médicos activos
    Entonces la respuesta de base de datos incluye al médico "med-1"
    Y la respuesta de base de datos incluye al médico "med-2"
    Y la respuesta de base de datos no incluye al médico "med-3"

  Escenario: Un médico con más de una especialidad aparece en el filtro de cada una de ellas
    Cuando se listan en la base de datos los médicos de la especialidad "esp-1"
    Entonces la respuesta de base de datos incluye al médico "med-1"
    Cuando se listan en la base de datos los médicos de la especialidad "esp-3"
    Entonces la respuesta de base de datos incluye al médico "med-1"
    Y el médico "med-1" de la respuesta tiene 2 especialidades

  Escenario: Un médico dado de baja mientras estaba visible deja de aparecer en la siguiente consulta
    Cuando se listan en la base de datos todos los médicos activos
    Entonces la respuesta de base de datos incluye al médico "med-2"
    Cuando se da de baja al médico "med-2" directamente en la base de datos
    Y se listan en la base de datos todos los médicos activos
    Entonces la respuesta de base de datos no incluye al médico "med-2"
    Y la consulta de disponibilidad del médico "med-2" se rechaza por médico no encontrado
