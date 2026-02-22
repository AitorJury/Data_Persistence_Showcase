"""
==========================================================================
SISTEMA DE GESTIÓN DE CONCESIONARIO - API REST MYSQL
==========================================================================

PASOS PREVIOS PARA EJECUCIÓN EN CLASE (PyCharm):
1. Instalación de dependencias:
    Terminal Pycharm: pip install flask peewee pymysql

2. Configuración en MySQL:
    - Conectar: mysql -u root -p  ->  abcd*1234.
    - Ejecutar el script 'script_mysql.sql' para crear la BD 'concesionario_mysql' y la tabla 'coches'.
    - Asegurarse de que el servidor MySQL esté activo.

3. Ejecución:
    - Run 'api_mysql.py' y verificar:
        * Todos: http://localhost:5002/recursos
        * Un coche: http://localhost:5002/recursos/1
        * Error 404: http://localhost:5002/recursos/6
==========================================================================
"""

from flask import Flask, jsonify, abort
from peewee import *
import pymysql

# Configuración del driver para compatibilidad entre Peewee y MySQL.
pymysql.install_as_MySQLdb()

app = Flask(__name__)

# Se define la conexión a la base de datos relacional con las credenciales establecidas.
db = MySQLDatabase('concesionario_mysql', 
                    user='root', 
                    password='abcd*1234', 
                    host='localhost', 
                    port=3306)

# Clase que representa la estructura de la tabla 'coches'.
class Coche(Model):
    id = IntegerField(primary_key=True)
    marca = CharField()
    modelo = CharField()
    anio = IntegerField()
    precio = IntegerField()
    combustible = CharField()

    class Meta:
        database = db
        table_name = 'coches'

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos
# Propósito: Listar todos los registros utilizando el método .dicts() del ORM.
# --------------------------------------------------------------------------
@app.route('/recursos', methods=['GET'])
def get_coches():
    try:
        # El método .dicts() convierte automáticamente los registros en diccionarios.
        query = Coche.select().dicts()
        return jsonify(list(query))
    except Exception as e:
        return jsonify({"error": "Error al conectar con MySQL", "msg": str(e)}), 500

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos/<id>
# Propósito: Obtener el detalle de un coche específico mediante su ID.
# --------------------------------------------------------------------------
@app.route('/recursos/<int:coche_id>', methods=['GET'])
def get_coche(coche_id):
    try:
        # Recuperamos la instancia mediante el método get_by_id del ORM.
        coche = Coche.get_by_id(coche_id)
        return jsonify({
            "id": coche.id,
            "marca": coche.marca,
            "modelo": coche.modelo,
            "anio": coche.anio,
            "precio": coche.precio,
            "combustible": coche.combustible
        })
    except DoesNotExist:
        # Gestión de error 404 si el registro no existe en la tabla.
        abort(404, description="Coche no encontrado en MySQL")

# --------------------------------------------------------------------------
# BLOQUE DE INICIO DEL SERVIDOR
# --------------------------------------------------------------------------
if __name__ == '__main__':
    # Se utiliza el puerto 5002 para diferenciarlo de las otras APIs.
    print("Servidor MySQL (Peewee) corriendo en http://localhost:5002/recursos")
    app.run(debug=True, port=5002)
