DROP TABLE IF EXISTS cita;
DROP TABLE IF EXISTS turno;
DROP TABLE IF EXISTS medico_consultorio;
DROP TABLE IF EXISTS medico_especialidad;
DROP TABLE IF EXISTS consultorio;
DROP TABLE IF EXISTS medico;
DROP TABLE IF EXISTS especialidad;

CREATE TABLE especialidad (
    id VARCHAR(64) PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE medico (
    id VARCHAR(64) PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE medico_especialidad (
    medico_id VARCHAR(64) NOT NULL REFERENCES medico(id),
    especialidad_id VARCHAR(64) NOT NULL REFERENCES especialidad(id),
    PRIMARY KEY (medico_id, especialidad_id)
);

CREATE TABLE consultorio (
    id VARCHAR(64) PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE medico_consultorio (
    medico_id VARCHAR(64) NOT NULL REFERENCES medico(id),
    consultorio_id VARCHAR(64) NOT NULL REFERENCES consultorio(id),
    PRIMARY KEY (medico_id, consultorio_id)
);

CREATE TABLE turno (
    id VARCHAR(64) PRIMARY KEY,
    medico_id VARCHAR(64) NOT NULL REFERENCES medico(id),
    consultorio_id VARCHAR(64) NOT NULL REFERENCES consultorio(id),
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado VARCHAR(16) NOT NULL,
    CHECK (hora_inicio < hora_fin)
);

-- turno_id es único: en este modelo cada turno tiene a lo sumo una Cita asociada
-- (CONFIRMADA u CANCELADA), lo que sirve de base para la futura historia de
-- confirmación de citas (fuera de alcance de esta funcionalidad); ver data-model.md.
CREATE TABLE cita (
    id VARCHAR(64) PRIMARY KEY,
    turno_id VARCHAR(64) NOT NULL UNIQUE REFERENCES turno(id),
    estado VARCHAR(16) NOT NULL,
    creada_en TIMESTAMP WITH TIME ZONE NOT NULL
);
