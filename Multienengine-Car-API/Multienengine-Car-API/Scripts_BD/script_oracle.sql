-- 1. Definición del Tipo de Objeto (User-Defined Type).
-- Agrupa los atributos del recurso en una estructura única.
CREATE
OR REPLACE TYPE coche_obj AS OBJECT (
    marca VARCHAR2 (50),
    modelo VARCHAR2 (50),
    anio NUMBER,
    precio NUMBER,
    combustible VARCHAR2 (30)
);

/
-- 2. Creación de la Tabla de Objetos.
-- Almacena el ID relacional y la instancia del objeto 'coche_obj'.
CREATE TABLE
    coches_obj_tab (id NUMBER PRIMARY KEY, datos coche_obj);

-- 3. Inserción de instancias mediante constructor de objeto.
INSERT INTO
    coches_obj_tab
VALUES
    (
        1,
        coche_obj ('Toyota', 'Corolla', 2022, 25000, 'Híbrido')
    );

INSERT INTO
    coches_obj_tab
VALUES
    (
        2,
        coche_obj ('Ford', 'Focus', 2021, 21000, 'Gasolina')
    );

INSERT INTO
    coches_obj_tab
VALUES
    (
        3,
        coche_obj ('Tesla', 'Model 3', 2023, 45000, 'Eléctrico')
    );

INSERT INTO
    coches_obj_tab
VALUES
    (
        4,
        coche_obj ('Seat', 'Ibiza', 2019, 15000, 'Diésel')
    );

INSERT INTO
    coches_obj_tab
VALUES
    (
        5,
        coche_obj ('Hyundai', 'Tucson', 2023, 32000, 'Híbrido')
    );

-- 4. Consolidación de la transacción.
COMMIT;

-- 5. Finalización de la sesión.
EXIT;
