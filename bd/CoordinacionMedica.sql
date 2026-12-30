
DROP DATABASE IF EXISTS CoordinacionMedica;
CREATE DATABASE CoordinacionMedica;
USE CoordinacionMedica;


-- Tablas
CREATE TABLE Usuarios(
    idUsuario INT NOT NULL AUTO_INCREMENT,
    nombreUsuario VARCHAR(20) NOT NULL UNIQUE,
    contrasenia CHAR(64) NOT NULL,               -- SHA-256 en hexadecimal
    rol ENUM('COORDINADORA', 'PERSONAL', 'ESTUDIANTE') NOT NULL,
    estaActivo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idUsuario)
);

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
    -- Sin UNIQUE: el correo de una cuenta dada de baja se puede volver a usar al
    -- modificar a otro integrante (FA02 de CU-20 solo lo impide con integrantes activos)
    correo VARCHAR(100) NOT NULL,
    rolPersonal ENUM('COORDINADORA', 'ADMINISTRATIVO', 'TUTOR') NOT NULL,
    credencialesEnviadas TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY(idPersonal),
    INDEX idxPersonalCorreo (correo)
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


CREATE TABLE Guardias(
    idGuardia INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    -- SET solo acepta los mismos dias que Horarios.diaDeLaSemana
    dias SET('LUNES', 'MARTES', 'MIERCOLES', 'JUEVES', 'VIERNES', 'SABADO', 'DOMINGO')
        NOT NULL,
    horaInicio TIME NOT NULL,
    horaFin TIME NOT NULL,
    -- Estudiante que cubre la guardia; su horario asignado debe cubrir dias y horas
    idEstudiante INT NOT NULL,
    estaActiva TINYINT(1) NOT NULL DEFAULT 1,
    -- Solo tiene valor si la guardia esta activa, asi el UNIQUE impide dos guardias
    -- activas con el mismo nombre y horario (FA02 de CU-16) sin bloquear las inactivas
    claveGuardiaActiva VARCHAR(200) GENERATED ALWAYS AS (
        CASE WHEN estaActiva = 1
            THEN CONCAT(LOWER(nombre), '|', dias, '|', horaInicio, '|', horaFin)
        END) VIRTUAL,
    PRIMARY KEY(idGuardia),
    CONSTRAINT uqGuardiasActivas UNIQUE (claveGuardiaActiva),
    -- Si horaFin es menor que horaInicio, la guardia termina al dia siguiente
    CONSTRAINT chkGuardiasHoras CHECK (horaFin <> horaInicio)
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

CREATE TABLE Calificaciones(
    idCalificacion INT NOT NULL AUTO_INCREMENT,
    idInscripcion INT NOT NULL UNIQUE,
    calificacion DECIMAL(4, 2) NOT NULL,
    fechaRegistro DATE NOT NULL,
    idResponsable INT NOT NULL,
    PRIMARY KEY(idCalificacion),
    CHECK (calificacion BETWEEN 0 AND 10)
);

CREATE TABLE Constancias(
    idConstancia INT NOT NULL AUTO_INCREMENT,
    -- El estudiante y el curso se obtienen de la inscripcion; no se repiten aqui
    idInscripcion INT NOT NULL UNIQUE,
    folio VARCHAR(30) NOT NULL UNIQUE,
    fechaEmision DATE NOT NULL,
    -- CU-15 genera la constancia pendiente y CU-18 la valida
    estado ENUM('PENDIENTE_DE_VALIDAR', 'VALIDADA') NOT NULL DEFAULT 'PENDIENTE_DE_VALIDAR',
    PRIMARY KEY(idConstancia)
);

-- Llaves foraneas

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

ALTER TABLE Calificaciones
ADD FOREIGN KEY (idInscripcion) REFERENCES Inscripciones(idInscripcion);

ALTER TABLE Calificaciones
ADD FOREIGN KEY (idResponsable) REFERENCES Usuarios(idUsuario);

ALTER TABLE Constancias
ADD FOREIGN KEY (idInscripcion) REFERENCES Inscripciones(idInscripcion);

ALTER TABLE Guardias
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

-- ---------------------------------------------------------------------
-- Datos de prueba (contrasenia de todos: 12345)
-- ---------------------------------------------------------------------

INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('jperez',     SHA2('12345', 256), 'COORDINADORA', 1),
    ('asanchez',   SHA2('12345', 256), 'PERSONAL',     0),
    ('mhernandez', SHA2('12345', 256), 'PERSONAL',     0),
    ('crivera',    SHA2('12345', 256), 'PERSONAL',     1),
    ('dortiz',     SHA2('12345', 256), 'PERSONAL',     1),
    ('lramirez',   SHA2('12345', 256), 'ESTUDIANTE',   1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno) VALUES
    (1, 'Juan',  'Perez',     'Garcia'),
    (2, 'Ana',   'Sanchez',   'Gonzalez'),
    (3, 'Maria', 'Hernandez', 'Garcia'),
    (4, 'Carlos', 'Rivera',   'Lopez'),
    (5, 'Daniel', 'Ortiz',    'Rojas'),
    (6, 'Luis',  'Ramirez',   'Torres');

-- [CAMBIO] Ahora requiere correo y rolPersonal
-- Carlos Rivera y Daniel Ortiz son el personal activo para mostrar CU-20 (Modificar/Dar de
-- baja personal): Carlos se puede editar y dar de baja; Daniel es Tutor con dos estudiantes
-- activos, para mostrar FA06 (asignaciones activas). Contrasenia: 12345
INSERT INTO Personal (idPersona, correo, rolPersonal, credencialesEnviadas) VALUES
    (1, 'jperez@clinica.mx',      'COORDINADORA',   1),
    (2, 'asanchez@clinica.mx',    'ADMINISTRATIVO', 1),
    (3, 'mhernandez@clinica.mx',  'TUTOR',          1),
    (4, 'crivera@clinica.mx',     'ADMINISTRATIVO', 1),
    (5, 'dortiz@clinica.mx',      'TUTOR',          1);

-- [CAMBIO] El segundo tutor es el integrante del personal Maria Hernandez
INSERT INTO Tutores (idPersonal, nombre, apellidoPaterno, apellidoMaterno, especialidad) VALUES
    (NULL, 'Roberto', 'Diaz',       'Lopez',   'Medicina Interna'),
    (3,    'Maria',   'Hernandez',  'Garcia',  'Pediatria');

-- Mas tutores de prueba
INSERT INTO Tutores (nombre, apellidoPaterno, apellidoMaterno, especialidad) VALUES
    ('Laura',   'Gomez',    'Rivera', 'Pediatria'),
    ('Fernando','Morales',  'Cruz',   'Cirugia General'),
    ('Patricia','Navarro',  'Silva',  'Ginecologia y Obstetricia');

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono) VALUES
    (6, 1, 'S24000001', 1, '1998-05-14', 'MASCULINO', '2281234567');

-- Mas estudiantes de prueba para visualizar la tabla de consulta
INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('alopez',     SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('lhernandez', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('mtorres',    SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('jcastillo',  SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('smendez',    SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('cvega',      SHA2('12345', 256), 'ESTUDIANTE', 1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno)
    SELECT idUsuario, 'Ana',    'Lopez',     'Garcia'  FROM Usuarios WHERE nombreUsuario = 'alopez'
    UNION ALL
    SELECT idUsuario, 'Luis',   'Hernandez', 'Ruiz'    FROM Usuarios WHERE nombreUsuario = 'lhernandez'
    UNION ALL
    SELECT idUsuario, 'Maria',  'Torres',    'Diaz'    FROM Usuarios WHERE nombreUsuario = 'mtorres'
    UNION ALL
    SELECT idUsuario, 'Jorge',  'Castillo',  'Perez'   FROM Usuarios WHERE nombreUsuario = 'jcastillo'
    UNION ALL
    SELECT idUsuario, 'Sofia',  'Mendez',    'Rojas'   FROM Usuarios WHERE nombreUsuario = 'smendez'
    UNION ALL
    SELECT idUsuario, 'Carlos', 'Vega',      'Morales' FROM Usuarios WHERE nombreUsuario = 'cvega';
-- INSERT ... SELECT reserva ids de mas; se reinicia el contador para que
-- los ids queden consecutivos (MySQL lo deja en MAX(id) + 1)
ALTER TABLE Personas AUTO_INCREMENT = 1;

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono)
    SELECT p.idPersona, 1, 'S24000002', 1, '1999-03-22', 'FEMENINO',  '2281112233' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'alopez'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000003', 1, '1998-11-02', 'MASCULINO', '2281445566' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'lhernandez'
    UNION ALL
    SELECT p.idPersona, NULL, 'S23000008', 2, '1997-07-18', 'FEMENINO',  '2281778899' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'mtorres'
    UNION ALL
    SELECT p.idPersona, NULL, 'S23000015', 2, '1997-01-30', 'MASCULINO', '2282001122' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'jcastillo'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000030', 1, '1999-09-09', 'FEMENINO',  '2282334455' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'smendez'
    UNION ALL
    SELECT p.idPersona, NULL, 'S22000004', 3, '1996-12-12', 'MASCULINO', '2282667788' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'cvega';
ALTER TABLE Estudiantes AUTO_INCREMENT = 1;

INSERT INTO Areas (nombre, descripcion) VALUES
    ('Urgencias', 'Area de atencion de urgencias');

-- Mas areas de prueba
INSERT INTO Areas (nombre, descripcion) VALUES
    ('Medicina Interna', 'Area de atencion de pacientes adultos hospitalizados'),
    ('Pediatria', 'Area de atencion medica de ninos y adolescentes'),
    ('Cirugia General', 'Area de procedimientos quirurgicos'),
    ('Ginecologia y Obstetricia', 'Area de atencion de la mujer y del embarazo');

INSERT INTO AreaEstudiante (idArea, idEstudiante) VALUES (1, 1);

INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin) VALUES
    (1, '2026-08-01', '2027-01-31');

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida) VALUES
    (1, 'LUNES',     '09:00', '13:00'),
    (1, 'MARTES',    '09:00', '13:00'),
    (1, 'MIERCOLES', '09:00', '13:00'),
    (1, 'JUEVES',    '09:00', '13:00'),
    (1, 'VIERNES',   '09:00', '13:00');

-- Estudiantes para la presentacion del registro de asistencia (camino correcto).
-- Cada uno tiene un horario de 1 minuto: la entrada es a tiempo hasta 5 minutos despues
-- de horaEntrada y la salida se permite desde horaSalida, asi que hay una ventana de
-- unos 5 minutos donde la asistencia queda NORMAL. Contrasenia de todos: 12345
INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('dramos', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('vcruz', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('rflores', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('pjimenez', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('egarcia', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('kmorales', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('ajuarez', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('nortega', SHA2('12345', 256), 'ESTUDIANTE', 1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno)
    SELECT idUsuario, 'Diego', 'Ramos', 'Ortiz' FROM Usuarios WHERE nombreUsuario = 'dramos'
    UNION ALL
    SELECT idUsuario, 'Valeria', 'Cruz', 'Medina' FROM Usuarios WHERE nombreUsuario = 'vcruz'
    UNION ALL
    SELECT idUsuario, 'Ricardo', 'Flores', 'Luna' FROM Usuarios WHERE nombreUsuario = 'rflores'
    UNION ALL
    SELECT idUsuario, 'Paola', 'Jimenez', 'Soto' FROM Usuarios WHERE nombreUsuario = 'pjimenez'
    UNION ALL
    SELECT idUsuario, 'Eduardo', 'Garcia', 'Reyes' FROM Usuarios WHERE nombreUsuario = 'egarcia'
    UNION ALL
    SELECT idUsuario, 'Karla', 'Morales', 'Vargas' FROM Usuarios WHERE nombreUsuario = 'kmorales'
    UNION ALL
    SELECT idUsuario, 'Andres', 'Juarez', 'Pineda' FROM Usuarios WHERE nombreUsuario = 'ajuarez'
    UNION ALL
    SELECT idUsuario, 'Natalia', 'Ortega', 'Campos' FROM Usuarios WHERE nombreUsuario = 'nortega';
ALTER TABLE Personas AUTO_INCREMENT = 1;

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono)
    SELECT p.idPersona, 1, 'S24000101', 1, '1999-01-15', 'MASCULINO', '2283000001' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'dramos'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000102', 1, '1999-02-15', 'FEMENINO', '2283000002' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'vcruz'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000103', 1, '1999-03-15', 'MASCULINO', '2283000003' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'rflores'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000104', 1, '1999-04-15', 'FEMENINO', '2283000004' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'pjimenez'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000105', 1, '1999-05-15', 'MASCULINO', '2283000005' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'egarcia'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000106', 1, '1999-06-15', 'FEMENINO', '2283000006' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'kmorales'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000107', 1, '1999-07-15', 'MASCULINO', '2283000007' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'ajuarez'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000108', 1, '1999-08-15', 'FEMENINO', '2283000008' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'nortega';
ALTER TABLE Estudiantes AUTO_INCREMENT = 1;

INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin)
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000101'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000102'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000103'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000104'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000105'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000106'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000107'
    UNION ALL
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula = 'S24000108';
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT a.idAsignacion, 'LUNES', '09:55', '09:56' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000101'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '09:55', '09:56' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000101'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '09:55', '09:56' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000101'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '09:55', '09:56' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000101'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '09:55', '09:56' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000101'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:00', '10:01' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000102'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:00', '10:01' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000102'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:00', '10:01' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000102'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:00', '10:01' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000102'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:00', '10:01' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000102'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:05', '10:06' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000103'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:05', '10:06' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000103'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:05', '10:06' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000103'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:05', '10:06' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000103'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:05', '10:06' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000103'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:10', '10:11' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000104'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:10', '10:11' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000104'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:10', '10:11' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000104'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:10', '10:11' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000104'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:10', '10:11' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000104'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:15', '10:16' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000105'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:15', '10:16' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000105'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:15', '10:16' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000105'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:15', '10:16' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000105'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:15', '10:16' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000105'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:20', '10:21' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000106'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:20', '10:21' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000106'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:20', '10:21' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000106'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:20', '10:21' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000106'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:20', '10:21' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000106'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:25', '10:26' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000107'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:25', '10:26' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000107'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:25', '10:26' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000107'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:25', '10:26' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000107'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:25', '10:26' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000107'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '10:30', '10:31' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000108'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '10:30', '10:31' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000108'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '10:30', '10:31' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000108'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '10:30', '10:31' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000108'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '10:30', '10:31' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000108';
ALTER TABLE Horarios AUTO_INCREMENT = 1;

-- Registro de Tutor de Daniel Ortiz y sus dos estudiantes activos (FA06 de CU-20)
INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('imartinez', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('cnavarro', SHA2('12345', 256), 'ESTUDIANTE', 1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno)
    SELECT idUsuario, 'Ivan', 'Martinez', 'Luna' FROM Usuarios WHERE nombreUsuario = 'imartinez'
    UNION ALL
    SELECT idUsuario, 'Claudia', 'Navarro', 'Rios' FROM Usuarios WHERE nombreUsuario = 'cnavarro';
ALTER TABLE Personas AUTO_INCREMENT = 1;

INSERT INTO Tutores (idPersonal, nombre, apellidoPaterno, apellidoMaterno, especialidad)
    SELECT pl.idPersonal, 'Daniel', 'Ortiz', 'Rojas', 'Medicina Familiar'
    FROM Personal pl JOIN Personas p ON p.idPersona = pl.idPersona
    JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'dortiz';
ALTER TABLE Tutores AUTO_INCREMENT = 1;

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono)
    SELECT p.idPersona, t.idTutor, 'S24000301', 1, '1999-03-21', 'MASCULINO', '2283100001'
    FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario
    JOIN Tutores t ON t.nombre = 'Daniel' AND t.apellidoPaterno = 'Ortiz'
    WHERE u.nombreUsuario = 'imartinez'
    UNION ALL
    SELECT p.idPersona, t.idTutor, 'S24000302', 1, '1999-10-02', 'FEMENINO', '2283100002'
    FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario
    JOIN Tutores t ON t.nombre = 'Daniel' AND t.apellidoPaterno = 'Ortiz'
    WHERE u.nombreUsuario = 'cnavarro';
ALTER TABLE Estudiantes AUTO_INCREMENT = 1;

-- Asignacion y horario (lunes a viernes de 09:00 a 13:00) para los estudiantes que aun no tienen
INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin)
    SELECT e.idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes e
    WHERE NOT EXISTS (SELECT 1 FROM Asignaciones a WHERE a.idEstudiante = e.idEstudiante);
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

-- Horarios mas largos y variados para elegir al registrar guardias (CU-16 y CU-17).
-- Son de estudiantes que no se usan en las pruebas de asistencia, asi que esas
-- pruebas no cambian; los demas reciben lunes a viernes de 09:00 a 13:00 abajo.
INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT a.idAsignacion, 'LUNES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000008'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000008'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000008'
    UNION ALL
    SELECT a.idAsignacion, 'LUNES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000015'
    UNION ALL
    SELECT a.idAsignacion, 'MIERCOLES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000015'
    UNION ALL
    SELECT a.idAsignacion, 'VIERNES', '14:00', '18:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S23000015'
    UNION ALL
    SELECT a.idAsignacion, 'MARTES', '08:00', '12:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000030'
    UNION ALL
    SELECT a.idAsignacion, 'JUEVES', '08:00', '12:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S24000030'
    UNION ALL
    SELECT a.idAsignacion, 'SABADO', '08:00', '14:00' FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante WHERE e.matricula = 'S22000004';
ALTER TABLE Horarios AUTO_INCREMENT = 1;

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT a.idAsignacion, d.dia, '09:00', '13:00'
    FROM Asignaciones a
    CROSS JOIN (SELECT 'LUNES' AS dia UNION ALL SELECT 'MARTES' UNION ALL SELECT 'MIERCOLES'
                UNION ALL SELECT 'JUEVES' UNION ALL SELECT 'VIERNES') d
    WHERE NOT EXISTS (SELECT 1 FROM Horarios h WHERE h.idAsignacion = a.idAsignacion);
ALTER TABLE Horarios AUTO_INCREMENT = 1;

-- =====================================================================
-- DATOS PARA PROBAR LOS FLUJOS DE ASISTENCIA (revision del proyecto)
-- Contrasenia de todos los usuarios: 12345
--
-- Reglas del sistema:
--   * La entrada es "a tiempo" si se registra maximo 5 minutos despues de la
--     horaEntrada del horario.
--   * La salida solo se puede registrar a partir de la horaSalida del horario.
--   * Al registrar la entrada, la asistencia queda INCOMPLETA. Al registrar la
--     salida queda NORMAL (entrada a tiempo) o ANOMALA (entrada tarde).
--   * La asistencia extemporanea la registra la coordinadora o el personal
--     desde Detalles del estudiante. Solo acepta fechas anteriores a hoy en las
--     que el estudiante tenia horario. Si ese dia no hay registro se crea uno
--     nuevo; si hay uno INCOMPLETA o ANOMALA se corrige; si es NORMAL o
--     EXTEMPORANEA se rechaza por duplicado.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1) Flujos ANOMALA e INCOMPLETA (se prueban en vivo, iniciando sesion
--    como el estudiante y entrando a "Registrar asistencia").
--    Estos dos estudiantes tienen horario TODOS los dias de 00:00 a 00:01,
--    asi que funcionan a cualquier hora en que se haga la revision:
--      - Registrar entrada: siempre llega tarde, sale el mensaje
--        "Registro fuera de horario, quedara marcado para revision".
--      - rmedina -> ANOMALA: registrar entrada y despues salida.
--        En el historial queda ANOMALA.
--      - hpena -> INCOMPLETA: registrar solo la entrada y no la salida.
--        En el historial queda INCOMPLETA.
--    Cada estudiante puede registrar una entrada y una salida por dia.
-- ---------------------------------------------------------------------
INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('rmedina', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('hpena',   SHA2('12345', 256), 'ESTUDIANTE', 1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno)
    SELECT idUsuario, 'Rosa', 'Medina', 'Ortiz' FROM Usuarios WHERE nombreUsuario = 'rmedina'
    UNION ALL
    SELECT idUsuario, 'Hugo', 'Pena',   'Salas' FROM Usuarios WHERE nombreUsuario = 'hpena';
ALTER TABLE Personas AUTO_INCREMENT = 1;

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono)
    SELECT p.idPersona, 1, 'S24000201', 1, '1999-04-10', 'FEMENINO',  '2284100001' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'rmedina'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000202', 1, '1998-08-21', 'MASCULINO', '2284100002' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'hpena';
ALTER TABLE Estudiantes AUTO_INCREMENT = 1;

INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin)
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula IN ('S24000201', 'S24000202');
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT a.idAsignacion, d.dia, '00:00', '00:01'
    FROM Asignaciones a
    JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante
    CROSS JOIN (SELECT 'LUNES' AS dia UNION ALL SELECT 'MARTES' UNION ALL SELECT 'MIERCOLES'
                UNION ALL SELECT 'JUEVES' UNION ALL SELECT 'VIERNES' UNION ALL SELECT 'SABADO'
                UNION ALL SELECT 'DOMINGO') d
    WHERE e.matricula IN ('S24000201', 'S24000202');
ALTER TABLE Horarios AUTO_INCREMENT = 1;

-- ---------------------------------------------------------------------
-- 2) Flujo EXTEMPORANEA (se prueba como coordinadora: jperez).
--    Consultar estudiantes > doble clic al estudiante >
--    "Registrar asistencia extemporanea". Horario de estos estudiantes:
--    lunes a viernes de 09:00 a 13:00.
-- ---------------------------------------------------------------------

-- 2a) Corregir una INCOMPLETA: Luis Ramirez (lramirez, S24000001) registro su
--     entrada el viernes 04/12/2026 pero olvido registrar la salida.
--     Prueba: fecha 04/12/2026, entrada 09:10, salida 13:00 -> pasa a EXTEMPORANEA.
INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, horaSalida, estado)
    SELECT a.idAsignacion, '2026-12-04', '09:10', NULL, 'INCOMPLETA'
    FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante
    WHERE e.matricula = 'S24000001';
ALTER TABLE Asistencias AUTO_INCREMENT = 1;

-- 2b) Corregir una ANOMALA: Luis Hernandez (lhernandez, S24000003) llego tarde
--     el jueves 03/12/2026 (09:40).
--     Prueba: fecha 03/12/2026, entrada 09:00, salida 13:00 -> pasa a EXTEMPORANEA.
INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, horaSalida, estado)
    SELECT a.idAsignacion, '2026-12-03', '09:40', '13:00', 'ANOMALA'
    FROM Asignaciones a JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante
    WHERE e.matricula = 'S24000003';
ALTER TABLE Asistencias AUTO_INCREMENT = 1;

-- 2c) Dia sin asistencia: Ana Lopez (alopez, S24000002) asistio de lunes 30/11
--     a jueves 03/12/2026, pero el viernes 04/12/2026 no tiene registro.
--     Prueba: fecha 04/12/2026, entrada 09:00, salida 13:00 -> se crea como EXTEMPORANEA.
-- 2d) Registro duplicado: con Ana Lopez y la fecha 03/12/2026 (ya es NORMAL),
--     sale "El estudiante ya cuenta con un registro de ese movimiento en la
--     fecha seleccionada".
-- 2e) Sin horario: con Ana Lopez y la fecha 05/12/2026 (sabado), sale
--     "El estudiante no tiene horario asignado en la fecha seleccionada".
INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, horaSalida, estado)
    SELECT a.idAsignacion, f.fecha, f.entrada, '13:00', 'NORMAL'
    FROM Asignaciones a
    JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante
    CROSS JOIN (SELECT '2026-11-30' AS fecha, '08:57' AS entrada UNION ALL SELECT '2026-12-01', '09:02'
                UNION ALL SELECT '2026-12-02', '08:55' UNION ALL SELECT '2026-12-03', '09:01') f
    WHERE e.matricula = 'S24000002';
ALTER TABLE Asistencias AUTO_INCREMENT = 1;

-- ---------------------------------------------------------------------
-- Estudiantes con horario nocturno, para las guardias nocturnas (CU-16 y CU-17)
-- Un bloque de horario no puede cruzar la medianoche y solo hay un bloque por dia, asi que
-- cada noche se guarda en dos dias: 20:00-23:59 el dia que empieza y 00:00-08:00 el dia
-- siguiente (turnos de noche en dias alternos). Para las guardias, 23:59 cuenta como fin
-- del dia. Contrasenia de ambos: 12345
--   - Fernando Ruiz (S24000401): noches de lunes, miercoles y viernes. Ya cubre la
--     guardia nocturna de ejemplo (lunes y miercoles de 20:00 a 08:00).
--   - Gabriela Soto (S24000402): noches de martes, jueves y sabado. Queda libre para
--     registrar una guardia nocturna, por ejemplo martes y jueves de 20:00 a 08:00.
-- ---------------------------------------------------------------------
INSERT INTO Usuarios (nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('fruiz', SHA2('12345', 256), 'ESTUDIANTE', 1),
    ('gsoto', SHA2('12345', 256), 'ESTUDIANTE', 1);

INSERT INTO Personas (idUsuario, nombre, apellidoPaterno, apellidoMaterno)
    SELECT idUsuario, 'Fernando', 'Ruiz', 'Castro' FROM Usuarios WHERE nombreUsuario = 'fruiz'
    UNION ALL
    SELECT idUsuario, 'Gabriela', 'Soto', 'Mendez' FROM Usuarios WHERE nombreUsuario = 'gsoto';
ALTER TABLE Personas AUTO_INCREMENT = 1;

INSERT INTO Estudiantes (idPersona, idTutor, matricula, anioResidencia, fechaNacimiento, sexo, telefono)
    SELECT p.idPersona, 1, 'S24000401', 1, '1998-03-14', 'MASCULINO', '2284300001' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'fruiz'
    UNION ALL
    SELECT p.idPersona, 1, 'S24000402', 1, '1999-06-02', 'FEMENINO',  '2284300002' FROM Personas p JOIN Usuarios u ON u.idUsuario = p.idUsuario WHERE u.nombreUsuario = 'gsoto';
ALTER TABLE Estudiantes AUTO_INCREMENT = 1;

INSERT INTO Asignaciones (idEstudiante, fechaInicio, fechaFin)
    SELECT idEstudiante, '2026-08-01', '2027-01-31' FROM Estudiantes WHERE matricula IN ('S24000401', 'S24000402');
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT a.idAsignacion, d.dia, d.entrada, d.salida
    FROM Asignaciones a
    JOIN Estudiantes e ON e.idEstudiante = a.idEstudiante
    JOIN (SELECT 'S24000401' AS matricula, 'LUNES' AS dia, '20:00' AS entrada, '23:59' AS salida
          UNION ALL SELECT 'S24000401', 'MARTES',    '00:00', '08:00'
          UNION ALL SELECT 'S24000401', 'MIERCOLES', '20:00', '23:59'
          UNION ALL SELECT 'S24000401', 'JUEVES',    '00:00', '08:00'
          UNION ALL SELECT 'S24000401', 'VIERNES',   '20:00', '23:59'
          UNION ALL SELECT 'S24000401', 'SABADO',    '00:00', '08:00'
          UNION ALL SELECT 'S24000402', 'MARTES',    '20:00', '23:59'
          UNION ALL SELECT 'S24000402', 'MIERCOLES', '00:00', '08:00'
          UNION ALL SELECT 'S24000402', 'JUEVES',    '20:00', '23:59'
          UNION ALL SELECT 'S24000402', 'VIERNES',   '00:00', '08:00'
          UNION ALL SELECT 'S24000402', 'SABADO',    '20:00', '23:59'
          UNION ALL SELECT 'S24000402', 'DOMINGO',   '00:00', '08:00') d
        ON d.matricula = e.matricula;
ALTER TABLE Horarios AUTO_INCREMENT = 1;

-- ---------------------------------------------------------------------
-- Orden de los ids: las asignaciones, sus horarios y sus asistencias se insertan en varios
-- bloques; se vuelven a numerar para que queden ordenados por estudiante, asignacion, dia y
-- fecha. Ninguna otra tabla hace referencia a estas tres
-- ---------------------------------------------------------------------
CREATE TEMPORARY TABLE AsignacionesAnteriores AS
    SELECT idAsignacion, idEstudiante, fechaInicio, fechaFin, estatus,
        ROW_NUMBER() OVER (ORDER BY idEstudiante, fechaInicio, idAsignacion) AS idNuevo
    FROM Asignaciones;
CREATE TEMPORARY TABLE HorariosAnteriores AS
    SELECT idAsignacion, diaDeLaSemana, horaEntrada, horaSalida FROM Horarios;
CREATE TEMPORARY TABLE AsistenciasAnteriores AS
    SELECT idAsignacion, fecha, horaEntrada, horaSalida, estado, idSupervisor FROM Asistencias;

DELETE FROM Asistencias WHERE idAsistencia > 0;
DELETE FROM Horarios WHERE idHorario > 0;
DELETE FROM Asignaciones WHERE idAsignacion > 0;
ALTER TABLE Asistencias AUTO_INCREMENT = 1;
ALTER TABLE Horarios AUTO_INCREMENT = 1;
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

INSERT INTO Asignaciones (idAsignacion, idEstudiante, fechaInicio, fechaFin, estatus)
    SELECT idNuevo, idEstudiante, fechaInicio, fechaFin, estatus FROM AsignacionesAnteriores
    ORDER BY idNuevo;
ALTER TABLE Asignaciones AUTO_INCREMENT = 1;

INSERT INTO Horarios (idAsignacion, diaDeLaSemana, horaEntrada, horaSalida)
    SELECT anterior.idNuevo, horario.diaDeLaSemana, horario.horaEntrada, horario.horaSalida
    FROM HorariosAnteriores horario
    JOIN AsignacionesAnteriores anterior ON anterior.idAsignacion = horario.idAsignacion
    ORDER BY anterior.idNuevo, horario.diaDeLaSemana, horario.horaEntrada;
ALTER TABLE Horarios AUTO_INCREMENT = 1;

INSERT INTO Asistencias (idAsignacion, fecha, horaEntrada, horaSalida, estado, idSupervisor)
    SELECT anterior.idNuevo, asistencia.fecha, asistencia.horaEntrada, asistencia.horaSalida,
        asistencia.estado, asistencia.idSupervisor
    FROM AsistenciasAnteriores asistencia
    JOIN AsignacionesAnteriores anterior ON anterior.idAsignacion = asistencia.idAsignacion
    ORDER BY anterior.idNuevo, asistencia.fecha;
ALTER TABLE Asistencias AUTO_INCREMENT = 1;

DROP TEMPORARY TABLE AsistenciasAnteriores;
DROP TEMPORARY TABLE HorariosAnteriores;
DROP TEMPORARY TABLE AsignacionesAnteriores;

-- ---------------------------------------------------------------------
-- Cursos de ejemplo (CU-11 a CU-15)
-- ---------------------------------------------------------------------
INSERT INTO Cursos (nombre, descripcion, horario, estaActivo) VALUES
    ('Primeros auxilios', 'Atencion inmediata de emergencias basicas', 'Lunes y miercoles 10:00-12:00', 1),
    ('Reanimacion cardiopulmonar', 'Tecnicas de RCP en adultos y pediatria', 'Martes y jueves 09:00-11:00', 1),
    ('Bioseguridad hospitalaria', 'Manejo de riesgos biologicos y residuos', 'Viernes 08:00-12:00', 1),
    ('Curso anterior (inactivo)', 'Curso dado de baja, solo para pruebas', 'Sabado 09:00-11:00', 0);

INSERT INTO Inscripciones (idEstudiante, idCurso, periodo, estaActiva)
    SELECT e.idEstudiante, c.idCurso, '2026-A', 1
    FROM Estudiantes e JOIN Cursos c ON c.nombre = 'Primeros auxilios'
    WHERE e.matricula IN ('S24000001', 'S24000002');
ALTER TABLE Inscripciones AUTO_INCREMENT = 1;

INSERT INTO Inscripciones (idEstudiante, idCurso, periodo, estaActiva)
    SELECT e.idEstudiante, c.idCurso, '2026-A', 1
    FROM Estudiantes e JOIN Cursos c ON c.nombre = 'Reanimacion cardiopulmonar'
    WHERE e.matricula = 'S24000003';
ALTER TABLE Inscripciones AUTO_INCREMENT = 1;

-- Inscritos sin constancia, para probar el CU-15
INSERT INTO Inscripciones (idEstudiante, idCurso, periodo, estaActiva)
    SELECT e.idEstudiante, c.idCurso, '2026-A', 1
    FROM Estudiantes e JOIN Cursos c ON c.nombre = 'Primeros auxilios'
    WHERE e.matricula IN ('S24000101', 'S24000102', 'S24000103');
ALTER TABLE Inscripciones AUTO_INCREMENT = 1;

-- ---------------------------------------------------------------------
-- Guardias de ejemplo (CU-16 y CU-17); cada estudiante tiene horario asignado que cubre
-- los dias y las horas de su guardia
-- ---------------------------------------------------------------------
INSERT INTO Guardias (nombre, descripcion, dias, horaInicio, horaFin, idEstudiante,
        estaActiva) VALUES
    ('Guardia de urgencias', 'Atencion en el area de urgencias adultos',
        'LUNES,MARTES,MIERCOLES,JUEVES,VIERNES', '09:00', '13:00',
        (SELECT idEstudiante FROM Estudiantes WHERE matricula = 'S24000001'), 1),
    ('Guardia de hospitalizacion', 'Cobertura de pacientes hospitalizados',
        'LUNES,MIERCOLES,VIERNES', '14:00', '18:00',
        (SELECT idEstudiante FROM Estudiantes WHERE matricula = 'S23000008'), 1),
    ('Guardia de pediatria', 'Apoyo en urgencias pediatricas',
        'MARTES,JUEVES', '08:00', '12:00',
        (SELECT idEstudiante FROM Estudiantes WHERE matricula = 'S24000030'), 1),
    ('Guardia nocturna de urgencias', 'Cobertura nocturna del area de urgencias',
        'LUNES,MIERCOLES', '20:00', '08:00',
        (SELECT idEstudiante FROM Estudiantes WHERE matricula = 'S24000401'), 1),
    ('Guardia anterior (inactiva)', 'Guardia dada de baja, solo para pruebas',
        'SABADO', '08:00', '14:00',
        (SELECT idEstudiante FROM Estudiantes WHERE matricula = 'S22000004'), 0);

-- ---------------------------------------------------------------------
-- Constancias de ejemplo (CU-15 y CU-18)
-- Dos quedan pendientes de validar y una ya validada, que no debe salir en el listado
-- ---------------------------------------------------------------------
INSERT INTO Constancias (idInscripcion, folio, fechaEmision, estado)
    SELECT i.idInscripcion, CONCAT('CONS-', LPAD(i.idInscripcion, 4, '0')), '2026-11-20',
        IF(e.matricula = 'S24000003', 'VALIDADA', 'PENDIENTE_DE_VALIDAR')
    FROM Inscripciones i
    JOIN Estudiantes e ON e.idEstudiante = i.idEstudiante
    WHERE e.matricula IN ('S24000001', 'S24000002', 'S24000003');
ALTER TABLE Constancias AUTO_INCREMENT = 1;
