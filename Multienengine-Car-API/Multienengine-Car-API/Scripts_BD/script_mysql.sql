-- Limpieza de entorno para evitar conflictos de duplicidad.
DROP DATABASE IF EXISTS concesionario_mysql;

CREATE DATABASE concesionario_mysql;

USE concesionario_mysql;

-- Estructura de la tabla relacional 'coches'.
CREATE TABLE
    coches (
        id INT PRIMARY KEY,
        marca VARCHAR(50),
        modelo VARCHAR(50),
        anio INT,
        precio INT,
        combustible VARCHAR(30)
    );

-- Inserción de datos inicial.
INSERT INTO
    coches (id, marca, modelo, anio, precio, combustible)
VALUES
    (1, 'Toyota', 'Corolla', 2022, 25000, 'Híbrido'),
    (2, 'Ford', 'Focus', 2021, 21000, 'Gasolina'),
    (3, 'Tesla', 'Model 3', 2023, 45000, 'Eléctrico'),
    (4, 'Seat', 'Ibiza', 2019, 15000, 'Diésel'),
    (5, 'Hyundai', 'Tucson', 2023, 32000, 'Híbrido');