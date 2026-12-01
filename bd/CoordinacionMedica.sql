-- =====================================================================
-- Esquema de la base de datos CoordinacionMedica
-- ADVERTENCIA: elimina la base de datos si ya existe y la crea de nuevo.
-- =====================================================================

DROP DATABASE IF EXISTS CoordinacionMedica;
CREATE DATABASE CoordinacionMedica;
USE CoordinacionMedica;

-- ---------------------------------------------------------------------
-- Tablas
-- ---------------------------------------------------------------------

-- Refleja el POJO Usuario: rol (enum Rol) y estaActivo (boolean)
CREATE TABLE Usuarios(
    idUsuario INT NOT NULL AUTO_INCREMENT,
    nombreUsuario VARCHAR(20) NOT NULL UNIQUE,
    contrasenia CHAR(64) NOT NULL,               -- SHA-256 en hexadecimal
    rol ENUM('COORDINADORA', 'PERSONAL', 'ESTUDIANTE') NOT NULL,
    estaActivo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idUsuario)
);

-- Ahora la persona es la que se liga al usuario (1:1)
CREATE TABLE Personas(
    idPersona INT NOT NULL AUTO_INCREMENT,
    idUsuario INT NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellidoPaterno VARCHAR(100),
    apellidoMaterno VARCHAR(100),
    PRIMARY KEY(idPersona)
);

CREATE TABLE Personal(
    idPersonal INT NOT NULL AUTO_INCREMENT,
    idPersona INT NOT NULL UNIQUE,
    correo VARCHAR(100),
    especialidad VARCHAR(100),
    numeroPersonal VARCHAR(20) UNIQUE,
    PRIMARY KEY(idPersonal)
);

CREATE TABLE Estudiantes(
    idEstudiante INT NOT NULL AUTO_INCREMENT,
    idPersona INT NOT NULL UNIQUE,
    idTutor INT,                                 -- un tutor por estudiante
    matricula VARCHAR(20) NOT NULL UNIQUE,
    anioResidencia INT NOT NULL,
    fechaNacimiento DATE NOT NULL,
    sexo VARCHAR(20) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    PRIMARY KEY(idEstudiante)
);

-- Catalogo: los tutores no son usuarios del sistema
CREATE TABLE Tutores(
    idTutor INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    apellidoPaterno VARCHAR(100),
    apellidoMaterno VARCHAR(100),
    especialidad VARCHAR(100),
    PRIMARY KEY(idTutor)
);

CREATE TABLE Areas(
    idArea INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    PRIMARY KEY(idArea)
);

CREATE TABLE AreaEstudiante(
    idAreaEstudiante INT NOT NULL AUTO_INCREMENT,
    idArea INT NOT NULL,
    idEstudiante INT NOT NULL,
    fechaAsignacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY(idAreaEstudiante)
);

CREATE TABLE Asignaciones(
    idAsignacion INT NOT NULL AUTO_INCREMENT,
    idEstudiante INT NOT NULL,
    fechaInicio DATE NOT NULL,
    fechaFin DATE,
    estatus ENUM('ACTIVA', 'FINALIZADA', 'CANCELADA') NOT NULL DEFAULT 'ACTIVA',
    PRIMARY KEY(idAsignacion),
    CHECK (fechaFin IS NULL OR fechaFin >= fechaInicio)
);

CREATE TABLE Horarios(
    idHorario INT NOT NULL AUTO_INCREMENT,
    idAsignacion INT NOT NULL,
    diaDeLaSemana ENUM('LUNES', 'MARTES', 'MIERCOLES', 'JUEVES',
                       'VIERNES', 'SABADO', 'DOMINGO') NOT NULL,
    horaEntrada TIME NOT NULL,
    horaSalida TIME NOT NULL,
    PRIMARY KEY(idHorario),
    UNIQUE (idAsignacion, diaDeLaSemana),
    CHECK (horaSalida > horaEntrada)
);

-- Una fila por dia. horaSalida admite NULL para las asistencias INCOMPLETA.
-- idSupervisor queda NULL hasta que un supervisor la modifica.
CREATE TABLE Asistencias(
    idAsistencia INT NOT NULL AUTO_INCREMENT,
    idAsignacion INT NOT NULL,
    fecha DATE NOT NULL,
    horaEntrada TIME NOT NULL,
    horaSalida TIME,
    estado ENUM('NORMAL', 'ANOMALA', 'INCOMPLETA', 'EXTEMPORANEA') NOT NULL,
    idSupervisor INT,
    PRIMARY KEY(idAsistencia),
    UNIQUE (idAsignacion, fecha),
    CHECK (horaSalida IS NULL OR horaSalida > horaEntrada)
);

CREATE TABLE Cursos(
    idCurso INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    horario VARCHAR(100) NOT NULL,
    estaActivo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idCurso)
);

CREATE TABLE Inscripciones(
    idInscripcion INT NOT NULL AUTO_INCREMENT,
    idEstudiante INT NOT NULL,
    idCurso INT NOT NULL,
    periodo VARCHAR(30) NOT NULL,
    estaActiva TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idInscripcion),
    UNIQUE (idEstudiante, idCurso, periodo)
);

-- Una fila por asignacion en AreaEstudiante; idAreaEstudiante es UNIQUE para
-- permitir reemplazar la calificacion existente con ON DUPLICATE KEY UPDATE.
CREATE TABLE Practicas(
    idPractica INT NOT NULL AUTO_INCREMENT,
    idAreaEstudiante INT NOT NULL UNIQUE,
    calificacion DECIMAL(4, 2) NOT NULL,
    periodo VARCHAR(30) NOT NULL,
    fechaRegistro DATE NOT NULL,
    idResponsable INT NOT NULL,
    PRIMARY KEY(idPractica),
    CHECK (calificacion BETWEEN 0 AND 10)
);

CREATE TABLE Constancias(
    idConstancia INT NOT NULL AUTO_INCREMENT,
    idInscripcion INT NOT NULL UNIQUE,
    folio VARCHAR(30) NOT NULL UNIQUE,
    fechaEmision DATE NOT NULL,
    nombreCurso VARCHAR(100) NOT NULL,
    nombreEstudiante VARCHAR(150) NOT NULL,
    periodo VARCHAR(30) NOT NULL,
    estado ENUM('VALIDA', 'NO_VALIDA') NOT NULL DEFAULT 'VALIDA',
    PRIMARY KEY(idConstancia)
);

-- ---------------------------------------------------------------------
-- Llaves foraneas
-- ---------------------------------------------------------------------

ALTER TABLE Personas
ADD FOREIGN KEY (idUsuario) REFERENCES Usuarios(idUsuario);

ALTER TABLE Personal
ADD FOREIGN KEY (idPersona) REFERENCES Personas(idPersona);

ALTER TABLE Estudiantes
ADD FOREIGN KEY (idPersona) REFERENCES Personas(idPersona);

ALTER TABLE Estudiantes
ADD FOREIGN KEY (idTutor) REFERENCES Tutores(idTutor);

ALTER TABLE AreaEstudiante
ADD FOREIGN KEY (idArea) REFERENCES Areas(idArea);

ALTER TABLE AreaEstudiante
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

ALTER TABLE Asignaciones
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

ALTER TABLE Horarios
ADD FOREIGN KEY (idAsignacion) REFERENCES Asignaciones(idAsignacion);

ALTER TABLE Asistencias
ADD FOREIGN KEY (idAsignacion) REFERENCES Asignaciones(idAsignacion);

ALTER TABLE Asistencias
ADD FOREIGN KEY (idSupervisor) REFERENCES Personal(idPersonal);

ALTER TABLE Inscripciones
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

ALTER TABLE Inscripciones
ADD FOREIGN KEY (idCurso) REFERENCES Cursos(idCurso);

ALTER TABLE Practicas
ADD FOREIGN KEY (idAreaEstudiante) REFERENCES AreaEstudiante(idAreaEstudiante);

ALTER TABLE Practicas
ADD FOREIGN KEY (idResponsable) REFERENCES Usuarios(idUsuario);

ALTER TABLE Constancias
ADD FOREIGN KEY (idInscripcion) REFERENCES Inscripciones(idInscripcion);

-- ---------------------------------------------------------------------
-- Datos de prueba (contrasenia de todos: 12345)
-- ---------------------------------------------------------------------

INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('jperez',     SHA2('12345', 256), 'COORDINADORA', 1),
    ('asanchez',   SHA2('12345', 256), 'PERSONAL',     0),
    ('mhernandez', SHA2('12345', 256), 'PERSONAL',     0),
    ('lramirez',   SHA2('12345', 256), 'ESTUDIANTE',   1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno) VALUES
    (1, 'Juan',  'Perez',     'Garcia'),
    (2, 'Ana',   'Sanchez',   'Gonzalez'),
    (3, 'Maria', 'Hernandez', 'Garcia'),
    (4, 'Luis',  'Ramirez',   'Torres');

INSERT INTO Personal (idPersona) VALUES
    (1),
    (2),
    (3);

INSERT INTO Tutores (nombre, apellidoPaterno, apellidoMaterno, especialidad) VALUES
    ('Roberto', 'Diaz', 'Lopez', 'Medicina Interna');

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono) VALUES
    (4, 1, 'S24000001', 1, '1998-05-14', 'MASCULINO', '2281234567');

INSERT INTO Areas (nombre, descripcion) VALUES
    ('Urgencias', 'Area de atencion de urgencias');

INSERT INTO AreaEstudiante (idArea, idEstudiante) VALUES (1, 1);

INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin) VALUES
    (1, '2026-08-01', '2027-01-31');

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida) VALUES
    (1, 'LUNES',     '09:00', '13:00'),
    (1, 'MARTES',    '09:00', '13:00'),
    (1, 'MIERCOLES', '09:00', '13:00'),
    (1, 'JUEVES',    '09:00', '13:00'),
    (1, 'VIERNES',   '09:00', '13:00');
