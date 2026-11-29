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
    nombre VARCHAR(100) NOT NULL,
    apellidoPaterno VARCHAR(100),
    apellidoMaterno VARCHAR(100),
    nombreUsuario VARCHAR(20) NOT NULL UNIQUE,
    contrasenia CHAR(64) NOT NULL,               -- SHA-256 en hexadecimal
    rol ENUM('COORDINADORA', 'PERSONAL') NOT NULL,
    estaActivo TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY(idUsuario)
);

CREATE TABLE Areas(
    idArea INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY(idArea)
);

CREATE TABLE Estudiantes(
    idEstudiante INT NOT NULL AUTO_INCREMENT,
    idUsuario INT NOT NULL,
    matricula VARCHAR(20) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    fechaNacimiento DATE NOT NULL,
    sexo VARCHAR(20) NOT NULL,
    anioResidencia INT NOT NULL,
    idArea INT,
    idTutor INT,
    PRIMARY KEY(idEstudiante)
);

CREATE TABLE Horarios(
    idHorario INT NOT NULL AUTO_INCREMENT,
    idEstudiante INT NOT NULL,
    diaSemana VARCHAR(15) NOT NULL,
    horaEntrada TIME NOT NULL,
    horaSalida TIME NOT NULL,
    PRIMARY KEY(idHorario)
);

CREATE TABLE Asistencias(
    idAsistencia INT NOT NULL AUTO_INCREMENT,
    idEstudiante INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    tipoMovimiento VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    PRIMARY KEY(idAsistencia)
);

-- ---------------------------------------------------------------------
-- Llaves foraneas
-- ---------------------------------------------------------------------

ALTER TABLE Estudiantes
ADD FOREIGN KEY (idUsuario) REFERENCES Usuarios(idUsuario);

ALTER TABLE Estudiantes
ADD FOREIGN KEY (idArea) REFERENCES Areas(idArea);

ALTER TABLE Estudiantes
ADD FOREIGN KEY (idTutor) REFERENCES Usuarios(idUsuario);

ALTER TABLE Horarios
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

ALTER TABLE Asistencias
ADD FOREIGN KEY (idEstudiante) REFERENCES Estudiantes(idEstudiante);

-- ---------------------------------------------------------------------
-- Datos de prueba (contrasenia de todos: 12345)
-- ---------------------------------------------------------------------

INSERT INTO Usuarios (nombre, apellidoPaterno, apellidoMaterno, nombreUsuario, contrasenia, rol, estaActivo) VALUES
    ('Juan',  'Perez',     'Garcia',   'jperez',     SHA2('12345', 256), 'COORDINADORA', 1),
    ('Ana',   'Sanchez',   'Gonzalez', 'asanchez',   SHA2('12345', 256), 'PERSONAL',     0),
    ('Maria', 'Hernandez', 'Garcia',   'mhernandez', SHA2('12345', 256), 'PERSONAL',     0);
