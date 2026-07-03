-- Especialidades
INSERT INTO especialidad (id, nombre) VALUES ('esp-1', 'Pediatría');
INSERT INTO especialidad (id, nombre) VALUES ('esp-2', 'Cardiología');
INSERT INTO especialidad (id, nombre) VALUES ('esp-3', 'Dermatología');

-- Médicos (med-3 está inactivo)
INSERT INTO medico (id, nombre, activo) VALUES ('med-1', 'Dra. Ana Torres', TRUE);
INSERT INTO medico (id, nombre, activo) VALUES ('med-2', 'Dr. Luis Paredes', TRUE);
INSERT INTO medico (id, nombre, activo) VALUES ('med-3', 'Dra. Carla Núñez', FALSE);

-- med-1 tiene dos especialidades (Pediatría y Dermatología) para cubrir el caso de
-- un médico asociado a más de una especialidad simultáneamente (ver spec.md, Edge Cases)
INSERT INTO medico_especialidad (medico_id, especialidad_id) VALUES ('med-1', 'esp-1');
INSERT INTO medico_especialidad (medico_id, especialidad_id) VALUES ('med-1', 'esp-3');
INSERT INTO medico_especialidad (medico_id, especialidad_id) VALUES ('med-2', 'esp-2');
INSERT INTO medico_especialidad (medico_id, especialidad_id) VALUES ('med-3', 'esp-1');

-- Consultorios (cons-3 está inactivo)
INSERT INTO consultorio (id, nombre, activo) VALUES ('cons-1', 'Consultorio 101', TRUE);
INSERT INTO consultorio (id, nombre, activo) VALUES ('cons-2', 'Consultorio 202', TRUE);
INSERT INTO consultorio (id, nombre, activo) VALUES ('cons-3', 'Consultorio 303', FALSE);

INSERT INTO medico_consultorio (medico_id, consultorio_id) VALUES ('med-1', 'cons-1');
INSERT INTO medico_consultorio (medico_id, consultorio_id) VALUES ('med-1', 'cons-3');
INSERT INTO medico_consultorio (medico_id, consultorio_id) VALUES ('med-2', 'cons-2');
INSERT INTO medico_consultorio (medico_id, consultorio_id) VALUES ('med-3', 'cons-1');

-- Turnos del día actual para med-1 (activo)
INSERT INTO turno (id, medico_id, consultorio_id, fecha, hora_inicio, hora_fin, estado)
    VALUES ('turno-1', 'med-1', 'cons-1', CURRENT_DATE, '08:00:00', '08:30:00', 'DISPONIBLE');
INSERT INTO turno (id, medico_id, consultorio_id, fecha, hora_inicio, hora_fin, estado)
    VALUES ('turno-2', 'med-1', 'cons-1', CURRENT_DATE, '08:30:00', '09:00:00', 'OCUPADO');
-- Turno en un consultorio inactivo: no MUST aparecer en la disponibilidad (FR-008)
INSERT INTO turno (id, medico_id, consultorio_id, fecha, hora_inicio, hora_fin, estado)
    VALUES ('turno-3', 'med-1', 'cons-3', CURRENT_DATE, '09:00:00', '09:30:00', 'DISPONIBLE');

-- Turnos del día actual para med-2 (activo)
INSERT INTO turno (id, medico_id, consultorio_id, fecha, hora_inicio, hora_fin, estado)
    VALUES ('turno-4', 'med-2', 'cons-2', CURRENT_DATE, '10:00:00', '10:30:00', 'DISPONIBLE');

-- Cita confirmada que ocupa turno-2
INSERT INTO cita (id, turno_id, estado, creada_en)
    VALUES ('cita-1', 'turno-2', 'CONFIRMADA', CURRENT_TIMESTAMP);
