-- =====================================================================
-- Esquema de la base de datos CoordinacionMedica
-- ADVERTENCIA: elimina la base de datos si ya existe y la crea de nuevo.
--
-- Unifica la rama m-new (Cursos, Inscripciones, Practicas, Constancias) con
-- los cambios de los casos de uso CU-16 a CU-20 (marcados con [CAMBIO] o
-- [NUEVA]):
--   [CAMBIO] Personal: se agregan rolPersonal y credencialesEnviadas, y
--            correo pasa a NOT NULL UNIQUE (CU-19 y CU-20).
--   [CAMBIO] Tutores: se agrega idPersonal para ligar a un Tutor registrado
--            como personal con su fila del catalogo (CU-20).
--   [CAMBIO] Constancias: se agrega estadoValidacion (CU-18). La columna
--            estado (VALIDA / NO_VALIDA) del CU-15 no se modifica.
--   [NUEVA]  Guardias (CU-16 y CU-17).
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

-- [CAMBIO] rolPersonal es el rol que elige la Coordinadora en CU-19.
-- Usuarios.rol vale COORDINADORA para rolPersonal COORDINADORA y PERSONAL
-- para ADMINISTRATIVO y TUTOR.
-- correo es UNICO entre todas las cuentas, activas o inactivas (CU-19/20).
-- especialidad solo aplica al TUTOR; para los demas roles queda vacia.
-- credencialesEnviadas indica si el correo con las credenciales ya salio.
-- La clase IntegrantePersonal del codigo se arma con Usuarios + Personas +
-- Personal.
CREATE TABLE Personal(
    idPersonal INT NOT NULL AUTO_INCREMENT,
    idPersona INT NOT NULL UNIQUE,
    correo VARCHAR(100) NOT NULL UNIQUE,
    rolPersonal ENUM('COORDINADORA', 'ADMINISTRATIVO', 'TUTOR') NOT NULL,
    especialidad VARCHAR(100),
    numeroPersonal VARCHAR(20) UNIQUE,
    credencialesEnviadas TINYINT(1) NOT NULL DEFAULT 0,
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

-- Catalogo de tutores que se asignan a los estudiantes.
-- [CAMBIO] idPersonal liga la fila con el integrante del personal que se
-- registro con rol TUTOR en CU-19 (NULL si el tutor solo existe en el
-- catalogo). Los estudiantes activos de un tutor del personal son los de
-- Estudiantes.idTutor = Tutores.idTutor con Usuarios.estaActivo = 1.
CREATE TABLE Tutores(
    idTutor INT NOT NULL AUTO_INCREMENT,
    idPersonal INT UNIQUE,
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
    -- [CAMBIO] CU-15 la genera en PENDIENTE_DE_VALIDAR y CU-18 la pasa a
    -- VALIDADA. Los INSERT del CU-15 no necesitan indicarla (usa el default).
    estadoValidacion ENUM('PENDIENTE_DE_VALIDAR', 'VALIDADA') NOT NULL
        DEFAULT 'PENDIENTE_DE_VALIDAR',
    PRIMARY KEY(idConstancia)
);

-- [NUEVA] Baja logica con estaActiva. La regla "no repetir nombre y horario
-- entre guardias activas" la valida el servicio (MySQL no tiene indice
-- unico parcial).
CREATE TABLE Guardias(
    idGuardia INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    horario VARCHAR(80) NOT NULL,
    estaActiva TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idGuardia),
    INDEX idxGuardiasNombreHorario (nombre, horario)
);

-- ---------------------------------------------------------------------
-- Llaves foraneas
-- ---------------------------------------------------------------------

ALTER TABLE Personas
ADD FOREIGN KEY (idUsuario) REFERENCES Usuarios(idUsuario);

ALTER TABLE Personal
ADD FOREIGN KEY (idPersona) REFERENCES Personas(idPersona);

ALTER TABLE Tutores
ADD FOREIGN KEY (idPersonal) REFERENCES Personal(idPersonal);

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

-- [CAMBIO] Ahora requiere correo y rolPersonal
INSERT INTO Personal (idPersona, correo, rolPersonal, especialidad, credencialesEnviadas) VALUES
    (1, 'jperez@coordinacion.com',     'COORDINADORA',   NULL,        1),
    (2, 'asanchez@coordinacion.com',   'ADMINISTRATIVO', NULL,        1),
    (3, 'mhernandez@coordinacion.com', 'TUTOR',          'Pediatria', 1);

-- [CAMBIO] El segundo tutor es el integrante del personal Maria Hernandez
INSERT INTO Tutores (idPersonal, nombre, apellidoPaterno, apellidoMaterno, especialidad) VALUES
    (NULL, 'Roberto', 'Diaz',      'Lopez',  'Medicina Interna'),
    (3,    'Maria',   'Hernandez', 'Garcia', 'Pediatria');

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

-- [NUEVO] Guardias de ejemplo (CU-16 y CU-17)
INSERT INTO Guardias (nombre, descripcion, horario, estaActiva) VALUES
    ('Urgencias', 'Atencion de urgencias medicas', 'Lunes a Viernes 08:00-16:00', 1),
    ('Quirofano', 'Apoyo en cirugias programadas', 'Sabado y Domingo 08:00-14:00', 1);

-- [NUEVO] Cursos, inscripciones y constancias de ejemplo (CU-18)
INSERT INTO Cursos (nombre, descripcion, horario, estaActivo) VALUES
    ('Reanimacion cardiopulmonar', 'Curso basico de RCP', 'Sabados 09:00-13:00', 1),
    ('Manejo de via aerea',        'Curso de intubacion',  'Viernes 10:00-14:00', 1);

INSERT INTO Inscripciones (idEstudiante, idCurso, periodo, estaActiva) VALUES
    (1, 1, '2026-A', 1),
    (1, 2, '2026-A', 1);

INSERT INTO Constancias (idInscripcion, folio, fechaEmision, nombreCurso, nombreEstudiante, periodo, estado, estadoValidacion) VALUES
    (1, 'CONS-0001', '2026-11-20', 'Reanimacion cardiopulmonar', 'Luis Ramirez Torres', '2026-A', 'VALIDA', 'PENDIENTE_DE_VALIDAR'),
    (2, 'CONS-0002', '2026-11-21', 'Manejo de via aerea',        'Luis Ramirez Torres', '2026-A', 'VALIDA', 'VALIDADA');
