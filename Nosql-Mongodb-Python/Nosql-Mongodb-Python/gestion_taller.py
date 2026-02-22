# pip install pymongo para conectar con MongoDB.
from pymongo import MongoClient
# pip install tabulate para generar tablas en la terminal.
from tabulate import tabulate

# Parametros de configuracion local para MongoDB.
MONGO_URI = 'mongodb://localhost:27017/'
DATABASE_NAME = 'TallerDB'

def mostrar_tabla(datos, titulo):
    """
    Formatea y muestra por consola una lista de diccionarios en formato de tabla.
    Utiliza la libreria tabulate para una presentacion profesional de los datos.
    """
    print(f"\n--- {titulo} ---")
    if not datos:
        print("No se encontraron registros para mostrar.")
        return
    
    # Se obtienen las cabeceras a partir de las llaves del primer documento.
    headers = datos[0].keys()
    tabla = [d.values() for d in datos]
    print(tabulate(tabla, headers=headers, tablefmt="grid"))

def ejecutar_consultas(coches):
    """
    Ejecuta las cuatro consultas requeridas por el enunciado:
    1. Filtrado por tipo de combustible.
    2. Filtrado por rango de precio (mayor a 30.000).
    3. Proyeccion selectiva de campos por año.
    4. Conteo total de documentos segun marca.
    """
    print("\nEJECUTANDO CONSULTAS SOBRE LA COLECCION 'COCHES'...")
    
    # Consulta 1: Vehiculos con motorizacion hibrida.
    hibridos = list(coches.find({"combustible": "Híbrido"}, {"_id": 0}))
    mostrar_tabla(hibridos, "COCHES HIBRIDOS")

    # Consulta 2: Vehiculos de gama alta por precio.
    caros = list(coches.find({"precio": {"$gt": 30000}}, {"_id": 0}))
    mostrar_tabla(caros, "COCHES > 30.000 EUROS")

    # Consulta 3: Proyeccion de marca y modelo del año 2023.
    modelos_23 = list(coches.find({"anio": 2023}, {"marca": 1, "modelo": 1, "_id": 0}))
    mostrar_tabla(modelos_23, "MODELOS DEL ANO 2023")

    # Consulta 4: Calculo de stock total para la marca Tesla.
    total_teslas = coches.count_documents({"marca": "Tesla"})
    print(f"\nTOTAL DE TESLAS EN STOCK: {total_teslas}")
    
    input("\nConsultas finalizadas. Presiona Enter para volver al menu...")

def gestionar_documentos(coches):
    """
    Implementa el flujo CRUD basico requerido:
    - Insercion de un nuevo vehiculo.
    - Modificacion del precio mediante su ID unico.
    - Eliminacion del registro para mantener la integridad de la base de datos.
    """
    print("\nOPERACIONES CRUD SOBRE DOCUMENTOS...")
    
    try:
        # Operacion de Insercion.
        nuevo_coche = {
            "marca": "Audi", 
            "modelo": "A3", 
            "anio": 2024, 
            "precio": 35000, 
            "combustible": "Gasolina"
        }
        res = coches.insert_one(nuevo_coche)
        
        # Verificacion de insercion mediante lectura inmediata.
        confirmado = coches.find_one({"_id": res.inserted_id})
        print(f"1. Insercion exitosa: {confirmado['marca']} {confirmado['modelo']} (ID: {res.inserted_id})")
        print("   Nota: Refresque MongoDB Compass para visualizar el nuevo registro.")
        input("   Presiona Enter para proceder con la modificacion del precio...")

        # Operacion de Actualizacion (Modificacion).
        coches.update_one({"_id": res.inserted_id}, {"$set": {"precio": 33000}})
        modificado = coches.find_one({"_id": res.inserted_id})
        print(f"2. Modificacion exitosa: Nuevo precio actualizado a {modificado['precio']}")
        input("   Presiona Enter para proceder con la eliminacion del registro...")

        # Operacion de Borrado (Eliminacion).
        coches.delete_one({"_id": res.inserted_id})
        if not coches.find_one({"_id": res.inserted_id}):
            print("3. Eliminacion exitosa: El registro ha sido borrado de la coleccion.")
        
    except Exception as e:
        print(f"Se ha producido un error durante las operaciones CRUD: {e}")
    
    input("\nFlujo CRUD finalizado. Presiona Enter para volver al menu...")

def gestionar_colecciones(db):
    """
    Demuestra la capacidad de gestion de esquemas en MongoDB:
    - Creacion de una nueva coleccion ('Reparaciones').
    - Insercion de datos para verificar persistencia.
    - Eliminacion completa de la coleccion de la base de datos.
    """
    print("\nGESTION DINAMICA DE COLECCIONES...")
    
    # Creacion implicita de la coleccion al insertar el primer documento.
    reparaciones = db['Reparaciones']
    reparaciones.insert_one({"descripcion": "Cambio de Frenos", "coste": 150})
    print("Coleccion 'Reparaciones' creada y documento de prueba insertado.")
    
    print("\nACCION REQUERIDA: Verifique la existencia de la coleccion en MongoDB Compass.")
    input("Presiona Enter tras la verificacion para eliminar la coleccion...")
    
    # Eliminacion de la coleccion completa.
    db.drop_collection('Reparaciones')
    print("Coleccion 'Reparaciones' eliminada satisfactoriamente.")
    input("\nPresiona Enter para volver al menu...")

def menu():
    """
    Punto de entrada principal de la aplicacion. Gestiona la conexion inicial
    y el bucle de interaccion con el usuario.
    """
    try:
        # Inicializacion del cliente y seleccion de base de datos.
        client = MongoClient(MONGO_URI)
        db = client[DATABASE_NAME]
        coches = db['Coches']
        
        # Verificacion de disponibilidad del servidor.
        client.admin.command('ping')
        print("Conexion con MongoDB establecida correctamente.")
    except Exception as e:
        print(f"Error critico: No se pudo conectar con el servidor MongoDB: {e}")
        return

    while True:
        # Interfaz de usuario por consola.
        print("\n" + "="*45)
        print("   SISTEMA DE GESTION DE TALLER - MONGODB   ")
        print("="*45)
        print("1. Ejecutar consultas requeridas")
        print("2. Gestion de documentos (CRUD)")
        print("3. Gestion de colecciones (Nueva coleccion)")
        print("4. Finalizar programa")
        print("="*45)
        
        opcion = input("Seleccione una opcion del menu: ")

        if opcion == "1":
            ejecutar_consultas(coches)
        elif opcion == "2":
            gestionar_documentos(coches)
        elif opcion == "3":
            gestionar_colecciones(db)
        elif opcion == "4":
            print("Cerrando conexion y finalizando aplicacion...")
            client.close()
            break
        else:
            # Manejo de entradas no validas.
            print(f"\nAVISO: La entrada '{opcion}' no es valida. Intente de nuevo (1-4).")
            input("Presiona Enter para continuar...")

if __name__ == "__main__":
    menu()
