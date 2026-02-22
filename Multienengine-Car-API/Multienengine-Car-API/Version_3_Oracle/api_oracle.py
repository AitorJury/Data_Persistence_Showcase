"""
==========================================================================
SISTEMA DE GESTIÓN DE CONCESIONARIO - API REST ORACLE
==========================================================================

PASOS PREVIOS PARA EJECUCIÓN EN CLASE (PyCharm):
1. Instalación de dependencias:
    Terminal Pycharm: pip install flask oracledb

2. Configuración en Oracle (Docker):
    - Asegurarse de que el contenedor Docker está encendido.
        * docker start oracle-taller  ->  (o nombre del contenedor)
        * docker exec -it oracle-taller sqlplus system/abcd*1234@//localhost:1521/xe
    - Haber ejecutado 'script_oracle.sql'.
    - Usuario: system / Contraseña: abcd*1234.

3. Ejecución:
    - Run 'api_oracle.py' y verificar:
        * Todos: http://localhost:5003/recursos
        * Un coche: http://localhost:5003/recursos/1
        * Error 404: http://localhost:5003/recursos/6
==========================================================================
"""

from flask import Flask, jsonify, abort
import oracledb

app = Flask(__name__)

# Se utiliza el usuario system con la contraseña actualizada abcd*1234.
DB_CONFIG = {
    "user": "system",
    "password": "abcd*1234", 
    "dsn": "localhost:1521/xe"
}

# Establece y retorna la conexión con el motor Oracle Database.
def get_db_connection():
    return oracledb.connect(**DB_CONFIG)

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos
# Propósito: Recuperar todos los objetos complejos de la base de datos objeto-relacional.
# --------------------------------------------------------------------------
@app.route('/recursos', methods=['GET'])
def get_recursos():
    conn = get_db_connection()
    cur = conn.cursor()
    
    # Consulta específica para extraer datos de la columna de tipo objeto.
    cur.execute("SELECT id, c.datos.marca, c.datos.modelo, c.datos.anio, c.datos.precio, c.datos.combustible FROM coches_obj_tab c")
    
    coches = []
    for row in cur.fetchall():
        coches.append({
            "id": row[0],
            "marca": row[1],
            "modelo": row[2],
            "anio": row[3],
            "precio": row[4],
            "combustible": row[5]
        })
    
    cur.close()
    conn.close()
    return jsonify(coches)

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos/<id>
# Propósito: Obtener un objeto específico filtrado por su clave primaria.
# --------------------------------------------------------------------------
@app.route('/recursos/<int:coche_id>', methods=['GET'])
def get_recurso(coche_id):
    conn = get_db_connection()
    cur = conn.cursor()
    
    # Uso de variables bind (:id) para prevenir inyección SQL.
    cur.execute("SELECT id, c.datos.marca, c.datos.modelo, c.datos.anio, c.datos.precio, c.datos.combustible FROM coches_obj_tab c WHERE id = :id", [coche_id])
    row = cur.fetchone()
    
    cur.close()
    conn.close()

    if row:
        return jsonify({
            "id": row[0],
            "marca": row[1],
            "modelo": row[2],
            "anio": row[3],
            "precio": row[4],
            "combustible": row[5]
        })
    
    # Error 404 personalizado para Oracle.
    abort(404, description="Vehículo objeto-relacional no encontrado.")

# --------------------------------------------------------------------------
# BLOQUE DE INICIO DEL SERVIDOR
# --------------------------------------------------------------------------
if __name__ == '__main__':
    # Se utiliza el puerto 5003 para esta versión específica.
    print("Servidor Oracle (Objeto-Relacional) activo en: http://localhost:5003/recursos")
    app.run(debug=True, port=5003)
