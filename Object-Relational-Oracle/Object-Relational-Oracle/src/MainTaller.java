import java.sql.*;
import java.util.Scanner;

/**
 * SISTEMA DE GESTION DE TALLER - MODELO OBJETO-RELACIONAL
 * * Implementación de una arquitectura de persistencia sobre Oracle XE
 * utilizando Tipos de Objetos (UDT), Herencia, Colecciones (Varray) y
 * Procedimientos
 * PL/SQL.
 * * @author Aitor Jury Rodriguez
 * 
 * @version 1.7.3
 */
public class MainTaller {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "EJEMPLO";
    private static final String PASS = "ejemplo";
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.println("STATUS: Conexion establecida con el servidor Oracle XE.");

            int opcion = -1;
            while (opcion != 0) {
                imprimirInterfazPrincipal();
                opcion = capturarOpcionMenu();

                try {
                    switch (opcion) {
                        case 1 -> listarRegistros(conn);
                        case 2 -> gestionarRegistroVehiculo(conn);
                        case 3 -> ejecutarProcedimientos(conn);
                        case 4 -> eliminarRegistro(conn);
                        case 0 -> System.out.println("INFO: Finalizando sesion de usuario.");
                        default -> System.out.println("AVISO: Codigo de operacion no valido.");
                    }
                } catch (OperationCancelledException e) {
                    System.out.println("INFO: Operacion cancelada por el usuario.");
                } catch (SQLException e) {
                    System.out.println("ERROR DB: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("FATAL ERROR: No se pudo establecer la conexion JDBC.");
        }
    }

    private static void imprimirInterfazPrincipal() {
        System.out.println("\n========================================================");
        System.out.println("           MODULO DE CONTROL OBJETO-RELACIONAL");
        System.out.println("========================================================");
        System.out.println("1. CONSULTA: Visualizar clientes y coches");
        System.out.println("2. TRANSACCION 1: Alta/Actualizacion de Vehiculo");
        System.out.println("3. ANALITICA: Ejecucion de Procedimientos PL/SQL");
        System.out.println("4. TRANSACCION 2: Borrado con Seguridad (ROLLBACK)");
        System.out.println("0. SALIR");
        System.out.print(">>> Seleccione protocolo de operacion: ");
    }

    private static void listarRegistros(Connection conn) throws SQLException {
        String sql = "SELECT ID_CLIENTE, NOMBRE, TELEFONOS, VEHICULO FROM SYSTEM.TABLA_CLIENTES ORDER BY ID_CLIENTE";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- VISUALIZACION DE ESTRUCTURAS DE DATOS ---");
            while (rs.next()) {
                Array arrayTelf = rs.getArray(3);
                String telfStr = (arrayTelf != null) ? String.join(", ", (String[]) arrayTelf.getArray()) : "N/A";

                Struct vehiculo = (Struct) rs.getObject(4);
                if (vehiculo != null) {
                    Object[] attrs = vehiculo.getAttributes();
                    System.out.printf("ID: %-3d | Propietario: %-15s | Telfs: [%s]%n",
                            rs.getInt(1), rs.getString(2), telfStr);
                    System.out.printf("      └─ Vehiculo: %s %s | Año: %s | Cert: %s%n",
                            attrs[1], attrs[2], attrs[3], attrs[4]);
                }
            }
        }
    }

    /**
     * REQUISITO: Gestión de transacciones y Persistencia de Objetos.
     * Gestiona tanto la inserción de nuevos registros como la actualización
     * de objetos complejos en clientes existentes.
     */
    private static void gestionarRegistroVehiculo(Connection conn) throws SQLException, OperationCancelledException {
        System.out.println("\n--- INICIO DE TRANSACCION 1: GESTION DE VEHICULO ---");

        System.out.print("ID Cliente: ");
        int id = Integer.parseInt(leerEntrada());
        boolean existe = validarId(conn, id);

        if (existe) {
            System.out.println("INFO: El cliente ya existe. Se procedera a actualizar su vehiculo.");
            System.out.print("¿Desea continuar con la actualizacion del coche? (S/N): ");
            if (!leerEntrada().equalsIgnoreCase("s"))
                throw new OperationCancelledException();
        }

        // Si es nuevo, pedimos nombre y teléfonos. Si existe, nos saltamos esto (ya los
        // tiene).
        String nombre = "";
        String[] telfs = new String[3];
        if (!existe) {
            nombre = leerObligatorio("Nombre: ");
            telfs[0] = leerObligatorio("Telefono 1: ");
            for (int i = 1; i < 3; i++) {
                System.out.print("Telefono " + (i + 1) + " (Opcional - Enter para omitir): ");
                String t = leerEntrada();
                telfs[i] = t.isEmpty() ? "0" : t;
            }
        }

        // Datos obligatorios del objeto Vehiculo (independiente de si el cliente existe
        // o no)
        String mat = leerObligatorio("Matricula: ");
        String marca = leerObligatorio("Marca: ");
        String modelo = leerObligatorio("Modelo: ");
        System.out.print("Año (1000-2000): ");
        int anio = Integer.parseInt(leerEntrada());

        // Mapeo del Tipo Objeto (UDT)
        Object[] structData = { mat, marca, modelo, anio, "CERT-SYS-" + id, 0.0 };
        Struct objetoVehiculo = conn.createStruct("SYSTEM.T_COCHE_HISTORICO_OBJ", structData);

        conn.setAutoCommit(false);

        try {
            if (!existe) {
                // Lógica de inserción para nuevo registro (incluye Varray)
                String sqlInsert = "INSERT INTO SYSTEM.TABLA_CLIENTES (ID_CLIENTE, NOMBRE, TELEFONOS, VEHICULO) " +
                        "VALUES (?, ?, SYSTEM.T_TELEFONOS_VARRAY(?, ?, ?), ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                    pstmt.setInt(1, id);
                    pstmt.setString(2, nombre);
                    pstmt.setString(3, telfs[0]);
                    pstmt.setString(4, telfs[1]);
                    pstmt.setString(5, telfs[2]);
                    pstmt.setObject(6, objetoVehiculo);
                    pstmt.executeUpdate();
                }
            } else {
                // Lógica de actualización: Solo modificamos el objeto VEHICULO del cliente
                // existente
                String sqlUpdate = "UPDATE SYSTEM.TABLA_CLIENTES SET VEHICULO = ? WHERE ID_CLIENTE = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                    pstmt.setObject(1, objetoVehiculo);
                    pstmt.setInt(2, id);
                    pstmt.executeUpdate();
                }
            }

            conn.commit();
            System.out.println("EXITO: Operacion consolidada correctamente (COMMIT).");
        } catch (SQLException e) {
            conn.rollback();
            System.err.println("INFO: Fallo en la operacion. Se ha ejecutado ROLLBACK.");
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static void ejecutarProcedimientos(Connection conn) throws SQLException {
        System.out.println("\n--- EJECUCION DE LOGICA PL/SQL ---");
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("BEGIN DBMS_OUTPUT.ENABLE(NULL); END;");
        }

        try (CallableStatement c1 = conn.prepareCall("{call SYSTEM.CONTARCOCHESANTIGUOS}")) {
            c1.execute();
        }
        try (CallableStatement c2 = conn.prepareCall("{call SYSTEM.CALCULARINGRESOSTALLER(1)}")) {
            c2.execute();
        }

        String bufSql = "BEGIN DBMS_OUTPUT.GET_LINE(?, ?); END;";
        try (CallableStatement csB = conn.prepareCall(bufSql)) {
            csB.registerOutParameter(1, Types.VARCHAR);
            csB.registerOutParameter(2, Types.NUMERIC);
            int st = 0;
            while (st == 0) {
                csB.execute();
                String msg = csB.getString(1);
                st = csB.getInt(2);
                if (st == 0 && msg != null)
                    System.out.println("SERVER LOG > " + msg);
            }
        }
    }

    private static void eliminarRegistro(Connection conn) throws SQLException, OperationCancelledException {
        System.out.print("\nID para eliminacion: ");
        int id = Integer.parseInt(leerEntrada());
        if (!validarId(conn, id)) {
            System.out.println("AVISO: ID no encontrado.");
            return;
        }

        conn.setAutoCommit(false);
        try (PreparedStatement pstmt = conn
                .prepareStatement("DELETE FROM SYSTEM.TABLA_CLIENTES WHERE ID_CLIENTE = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();

            System.out.print("SISTEMA: ¿Confirmar cambios permanentemente? (S/N): ");
            if (leerEntrada().equalsIgnoreCase("s")) {
                conn.commit();
                System.out.println("EXITO: Transaccion cerrada satisfactoriamente.");
            } else {
                conn.rollback();
                System.out.println("INFO: Transaccion anulada. Datos restaurados.");
            }
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private static boolean validarId(Connection conn, int id) throws SQLException {
        try (PreparedStatement p = conn
                .prepareStatement("SELECT count(*) FROM SYSTEM.TABLA_CLIENTES WHERE ID_CLIENTE=?")) {
            p.setInt(1, id);
            ResultSet rs = p.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    private static String leerEntrada() throws OperationCancelledException {
        String ent = sc.nextLine().trim();
        if (ent.equalsIgnoreCase("EXIT"))
            throw new OperationCancelledException();
        return ent;
    }

    private static String leerObligatorio(String msg) throws OperationCancelledException {
        while (true) {
            System.out.print(msg);
            String t = leerEntrada();
            if (t.isEmpty())
                System.out.println("ERROR: El campo es obligatorio.");
            else
                return t;
        }
    }

    private static int capturarOpcionMenu() {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            return -1;
        }
    }

    private static class OperationCancelledException extends Exception {
    }
}
