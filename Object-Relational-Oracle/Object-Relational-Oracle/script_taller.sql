/**
 * PROYECTO: Sistema de Gestion Objeto-Relacional (ORDBMS) - Taller de Vehiculos Clasicos
 * DESCRIPCION: Script de despliegue integral que define la arquitectura de datos, 
 * logica de negocio en servidor (PL/SQL) y politicas transaccionales.
 * AUTOR: Aitor Jury Rodriguez
 * FECHA: 15 de enero de 2026
 */
-- ======================================================================
-- 1. LIMPIEZA DE ENTORNO (DDL)
-- ======================================================================
-- Eliminacion controlada de estructuras previas para asegurar un despliegue limpio.
DROP TABLE TABLA_TALLERES CASCADE CONSTRAINTS;

DROP TABLE TABLA_CLIENTES CASCADE CONSTRAINTS;

DROP TYPE T_REPARACION_TAB FORCE;

DROP TYPE T_REPARACION_OBJ FORCE;

DROP TYPE T_COCHE_HISTORICO_OBJ FORCE;

DROP TYPE T_COCHE_OBJ FORCE;

DROP TYPE T_TELEFONOS_VARRAY FORCE;

-- ======================================================================
-- 2. DEFINICION DE TIPOS DE DATOS ESTRUCTURADOS (UDT)
-- ======================================================================
-- Definicion de Varray para contactos telefonicos (Requisito: Coleccion Varray)
CREATE
OR REPLACE TYPE T_TELEFONOS_VARRAY AS VARRAY (3) OF VARCHAR2 (15);

/
-- Superclase de Vehiculo (Requisito: Herencia y Metodos)
CREATE
OR REPLACE TYPE T_COCHE_OBJ AS OBJECT (
    matricula VARCHAR2 (10),
    marca VARCHAR2 (20),
    modelo VARCHAR2 (20),
    anio NUMBER (4),
    MEMBER FUNCTION es_clasico RETURN VARCHAR2
) NOT FINAL;

/
-- Cuerpo de la Superclase: Logica de evaluacion de antiguedad
CREATE
OR REPLACE TYPE BODY T_COCHE_OBJ AS MEMBER FUNCTION es_clasico RETURN VARCHAR2 IS BEGIN IF anio < 2000 THEN RETURN 'SI';

ELSE RETURN 'NO';

END IF;

END;

END;

/
-- Subclase: Especializacion mediante Herencia (Requisito: Herencia)
CREATE
OR REPLACE TYPE T_COCHE_HISTORICO_OBJ UNDER T_COCHE_OBJ (
    num_cert_historico VARCHAR2 (20),
    valor_estimado NUMBER (10, 2)
);

/
-- Definicion de estructura para registros de servicio
CREATE
OR REPLACE TYPE T_REPARACION_OBJ AS OBJECT (
    id_rep NUMBER,
    descripcion VARCHAR2 (100),
    coste NUMBER (8, 2)
);

/
-- Definicion de Tabla Anidada para el historial tecnico (Requisito: Tabla Anidada)
CREATE
OR REPLACE TYPE T_REPARACION_TAB AS TABLE OF T_REPARACION_OBJ;

/
-- ======================================================================
-- 3. DEFINICION DE ESTRUCTURAS DE ALMACENAMIENTO (TABLES)
-- ======================================================================
-- Tabla maestra de Clientes con persistencia de objetos complejos y Varrays
CREATE TABLE
    TABLA_CLIENTES (
        id_cliente NUMBER PRIMARY KEY,
        nombre VARCHAR2 (50),
        telefonos T_TELEFONOS_VARRAY,
        vehiculo T_COCHE_OBJ
    );

-- Tabla de Talleres con gestion de almacenamiento fisico para datos anidados
CREATE TABLE
    TABLA_TALLERES (
        id_taller NUMBER PRIMARY KEY,
        nombre_taller VARCHAR2 (50),
        historial_servicios T_REPARACION_TAB
    ) NESTED TABLE historial_servicios STORE AS TABLA_ANIDADA_REPARACIONES;

-- ======================================================================
-- 4. CAPA DE LOGICA DE NEGOCIO (PL/SQL - PROCEDIMIENTOS)
-- ======================================================================
-- Procedimiento 1: Analisis financiero (Requisito: Datos calculados)
CREATE
OR REPLACE PROCEDURE CalcularIngresosTaller (p_id IN NUMBER) AS v_total NUMBER;

BEGIN
-- Desanidacion de tabla mediante clausula TABLE y uso de alias
SELECT
    SUM(h.coste) INTO v_total
FROM
    TABLA_TALLERES t,
    TABLE (t.historial_servicios) h
WHERE
    t.id_taller = p_id;

DBMS_OUTPUT.PUT_LINE (
    'SERVER LOG: Ingresos totales taller ' || p_id || ': ' || NVL (v_total, 0) || ' euros'
);

END;

/
-- Procedimiento 2: Auditoria de inventario (Requisito: Datos calculados)
CREATE
OR REPLACE PROCEDURE ContarCochesAntiguos AS v_total NUMBER;

BEGIN
-- Consulta polimorfica sobre atributos de objetos almacenados
SELECT
    COUNT(*) INTO v_total
FROM
    TABLA_CLIENTES c
WHERE
    c.vehiculo.anio < 2000;

DBMS_OUTPUT.PUT_LINE (
    'SERVER LOG: Coches antiguos registrados: ' || v_total
);

END;

/
-- ======================================================================
-- 5. PERSISTENCIA INICIAL Y GESTION DE DATOS (DML)
-- ======================================================================
-- Insercion en Tabla con Tabla Anidada inicializada
INSERT INTO
    TABLA_TALLERES
VALUES
    (
        1,
        'Classic Motors Corporate',
        T_REPARACION_TAB ()
    );

-- Insercion en Tabla con Varray y Objeto Subclase (Herencia)
INSERT INTO
    TABLA_CLIENTES
VALUES
    (
        1,
        'Pedro Marmol',
        T_TELEFONOS_VARRAY ('600111222', '915554433'),
        T_COCHE_HISTORICO_OBJ (
            'M-1234-AB',
            'Seat',
            '600',
            1975,
            'CERT-H-99',
            12000
        )
    );

-- Insercion en coleccion anidada mediante subconsulta
INSERT INTO
    TABLE (
        SELECT
            historial_servicios
        FROM
            TABLA_TALLERES
        WHERE
            id_taller = 1
    )
VALUES
    (
        T_REPARACION_OBJ (
            101,
            'Mantenimiento preventivo carburacion',
            450.00
        )
    );

-- ======================================================================
-- 6. CONTROL TRANSACCIONAL Y CONSULTAS DE AUDITORIA
-- ======================================================================
-- Consulta de desanidacion (Flattening) sobre Varray
SELECT
    nombre,
    t.column_value as TELEFONO
FROM
    TABLA_CLIENTES c,
    TABLE (c.telefonos) t;

-- Transaccion 1: Actualizacion de estado y consolidacion (COMMIT)
UPDATE TABLA_CLIENTES c
SET
    c.vehiculo.anio = 1976
WHERE
    id_cliente = 1;

COMMIT;

-- Transaccion 2: Operacion de borrado y reversión (ROLLBACK)
DELETE FROM TABLA_CLIENTES
WHERE
    id_cliente = 1;

ROLLBACK;

-- Validacion final de procedimientos almacenados
SET
    SERVEROUTPUT ON;

EXEC CalcularIngresosTaller (1);

EXEC ContarCochesAntiguos;