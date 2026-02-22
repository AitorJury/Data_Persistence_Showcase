"""
==========================================================================
SISTEMA DE GESTIÓN DE CONCESIONARIO - API REST MONGODB
==========================================================================

PASOS PREVIOS PARA EJECUCIÓN EN CLASE (PyCharm):
1. Instalación de dependencias:
    Terminal Pycharm: pip install flask pymongo

2. Configuración en MongoDB Compass:
    - Crear base de datos con nombre: 'concesionario'.
    - Crear colección con nombre: 'coches'.
    - Importar el archivo 'coches.json'.
    - Asegurarse de que la conexión en MongoDB Compass esté activo.

3. Ejecución:
    - Run 'api_mongo.py' y verificar:
        * Todos: http://localhost:5001/recursos
        * Un coche: http://localhost:5001/recursos/1
        * Error 404: http://localhost:5001/recursos/6
==========================================================================
"""

from flask import Flask, jsonify, abort
from pymongo import MongoClient

# Inicialización de la aplicación Flask.
app = Flask(__name__)

# Se establece la conexión con el servidor (localhost) y el puerto estándar 27017.
client = MongoClient('mongodb://localhost:27017/')
db = client['concesionario']
coleccion = db['coches']

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos
# Propósito: Recuperar el listado completo de documentos en formato JSON.
# --------------------------------------------------------------------------
@app.route('/recursos', methods=['GET'])
def get_coches():
    try:
        # Convertimos el cursor de MongoDB a una lista de Python.
        coches = list(coleccion.find({}, {'_id': 0}))
        return jsonify(coches)
    except Exception as e:
        return jsonify({"error": "Error al conectar con la BD Documental", "msg": str(e)}), 500

# --------------------------------------------------------------------------
# ENDPOINT: GET /recursos/<id>
# Propósito: Recuperar un elemento específico por su identificador único.
# --------------------------------------------------------------------------
@app.route('/recursos/<int:coche_id>', methods=['GET'])
def get_coche(coche_id):
    coche = coleccion.find_one({'id': coche_id}, {'_id': 0})
    # Si el resultado es None, se gestiona error 404.
    if coche is None:
        # Gestión de error obligatoria.
        abort(404, description="Recurso no encontrado: El ID especificado no existe en MongoDB.")
    return jsonify(coche)

# --------------------------------------------------------------------------
# BLOQUE DE INICIO DEL SERVIDOR
# --------------------------------------------------------------------------
if __name__ == '__main__':
    # Se utiliza el puerto 5001 para esta versión de la API.
    print("Iniciando servicio MongoDB en: http://localhost:5001/recursos")
    app.run(debug=True, port=5001)
