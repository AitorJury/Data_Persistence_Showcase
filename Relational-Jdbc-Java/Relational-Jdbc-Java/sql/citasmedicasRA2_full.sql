-- Base de datos
CREATE DATABASE IF NOT EXISTS RA2_UD2_full;
USE RA2_UD2_full;

-- Tabla medicos
DROP TABLE IF EXISTS medicos;
CREATE TABLE medicos (
  id_medico INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(50) NOT NULL,
  apellidos VARCHAR(50),
  especialidad VARCHAR(30),
  telefono VARCHAR(15),
  email VARCHAR(50),
  fecha_alta DATE,
  PRIMARY KEY (id_medico)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO medicos VALUES
(1,'Laura','Torres Sánchez','Cardiología','600123456','laura.torres@hospital.com','2022-01-10'),
(2,'José','Pérez Gómez','Pediatría','600654321','jose.perez@hospital.com','2023-03-05'),
(3,'Ana','Gómez Ruiz','Dermatología','600789456','ana.gomez@hospital.com','2024-06-20');

-- Tabla pacientes
DROP TABLE IF EXISTS pacientes;
CREATE TABLE pacientes (
  id_paciente INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(50) NOT NULL,
  apellidos VARCHAR(50),
  telefono VARCHAR(15),
  email VARCHAR(50),
  fecha_nacimiento DATE,
  PRIMARY KEY (id_paciente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO pacientes VALUES
(1,'Juan','Pérez Gómez','666111222','juanp@gmail.com','1990-05-10'),
(2,'María','López Díaz','677222333','mariald@gmail.com','1985-08-22'),
(3,'Carlos','Ruiz Martín','688333444','carlosrm@gmail.com','2000-02-15');

-- Tabla citas
DROP TABLE IF EXISTS citas;
CREATE TABLE citas (
  id_cita INT NOT NULL AUTO_INCREMENT,
  id_paciente INT,
  id_medico INT,
  fecha_cita DATETIME,
  motivo VARCHAR(100),
  estado ENUM('Pendiente','Completada','Cancelada') DEFAULT 'Pendiente',
  PRIMARY KEY (id_cita),
  KEY (id_paciente),
  KEY (id_medico),
  CONSTRAINT citas_ibfk_1 FOREIGN KEY (id_paciente) REFERENCES pacientes (id_paciente) ON DELETE CASCADE,
  CONSTRAINT citas_ibfk_2 FOREIGN KEY (id_medico) REFERENCES medicos (id_medico) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO citas VALUES
(1,1,1,'2025-11-10 09:30:00','Revisión anual','Pendiente'),
(2,2,2,'2025-11-11 10:00:00','Fiebre y tos','Pendiente'),
(3,3,3,'2025-11-12 11:15:00','Revisión de piel','Pendiente'),
(4,1,2,'2025-11-15 12:00:00','Chequeo pediátrico para su hijo','Pendiente');

-- Procedimientos
DELIMITER $$

CREATE PROCEDURE AusenciaMedico(
    IN idMedico INT,
    IN fechaInicio DATETIME,
    IN fechaFin DATETIME,
    IN idMedicoSustituto INT
)
BEGIN
    UPDATE citas
    SET id_medico = idMedicoSustituto
    WHERE id_medico = idMedico
      AND fecha_cita BETWEEN fechaInicio AND fechaFin;
END $$

CREATE PROCEDURE DarVacacionesMedico(
    IN idMedico INT,
    IN idMedicoSustituto INT
)
BEGIN
    UPDATE citas
    SET id_medico = idMedicoSustituto
    WHERE id_medico = idMedico;
END $$

DELIMITER ;
