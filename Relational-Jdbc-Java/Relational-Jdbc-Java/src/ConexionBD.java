import java.sql.*;
import java.util.Scanner;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/RA2_UD2_full";
    private static final String USR = "root";
    private static final String PWD = "abcd*1234";
    private Connection connection;

    // Abrir la conexión a la base de datos
    public void openConnection() {
        try {
            System.out.println("\nConectando...");
            connection = DriverManager.getConnection(URL, USR, PWD);
            System.out.println("Conexión establecida correctamente\n");

        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage() + "\n");
        }
    }

    // Cerrar la conexión a la base de datos
    public void closeConnection() {
        try {
            System.out.println("\nDesconectando...");
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexión cerrada correctamente\n");
            }

        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.getMessage() + "\n");
        }
    }

    // Mostrar metadatos de la base de datos
    public void showMetadata() {
        try {
            DatabaseMetaData md = connection.getMetaData();

            System.out.println("\n---------- METADATOS DE LA BASE DE DATOS  ----------");
            System.out.println("Nombre del SGBD: " + md.getDatabaseProductName());
            System.out.println("Versión: " + md.getDatabaseProductVersion());
            System.out.println("Usuario conectado: " + md.getUserName());
            System.out.println("\nTablas disponibles:");

            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery("SHOW TABLES");

            System.out.println("\n---------- TABLAS DE LA BASE DE DATOS  ----------");
            while (rs.next()) {
                System.out.println(" - " + rs.getString(1));
            }

            System.out.println();

            st.close();
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error al obtener metadatos: " + e.getMessage() + "\n");
        }
    }

    // Consulta sobre el contenido de la tabla Pacientes
    public void showPatients() {
        try {
            String sql = "SELECT * FROM pacientes";
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n----------    PACIENTES    ----------");
            while (rs.next()) {
                System.out.println(rs.getInt("id_paciente") + " - " +
                        rs.getString("nombre") + " " +
                        rs.getString("apellidos") + " - " +
                        rs.getString("telefono"));
            }

            System.out.println();

            st.close();
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error al consultar pacientes: " + e.getMessage() + "\n");
        }
    }

    // Consulta sobre el contenido de la tabla Médicos
    public void showDoctors() {
        try {
            String sql = "SELECT * FROM medicos";
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n----------    MÉDICOS    ----------");
            while (rs.next()) {
                System.out.println(rs.getInt("id_medico") + " - " +
                        rs.getString("nombre") + " " +
                        rs.getString("apellidos") + " - " +
                        rs.getDate("fecha_alta") + " - " +
                        rs.getString("especialidad") + " - " +
                        rs.getString("telefono"));
            }

            System.out.println();

            st.close();
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error al consultar médicos: " + e.getMessage() + "\n");
        }
    }

    // Consulta sobre el contenido de la tabla Citas
    public void showAppointments() {
        try {
            String sql = "SELECT * FROM citas";

            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n----------    LISTADO DE CITAS MÉDICAS    ----------");
            while (rs.next()) {
                System.out.println("Cita " +
                        rs.getInt("id_cita") + " - " +
                        rs.getTimestamp("fecha_cita") + " - " +
                        rs.getString("motivo") + " (" +
                        rs.getString("estado") + ")");
            }

            System.out.println();

            st.close();
            rs.close();
        } catch (SQLException e) {
            System.out.println("Error al consultar citas: " + e.getMessage() + "\n");
        }
    }

    // Insertar Paciente
    public void insertPatient(Scanner read) {
        try {
            read.nextLine();
            System.out.println("Nombre: ");
            String name = read.nextLine();
            System.out.println("Apellidos: ");
            String surname = read.nextLine();
            System.out.println("Teléfono: ");
            String phone = read.nextLine();

            String sql = "INSERT INTO pacientes (nombre, apellidos, telefono) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, surname);
            ps.setString(3, phone);
            ps.executeUpdate();

            System.out.println("Paciente insertado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al insertar paciente: " + e.getMessage() + "\n");
        }
    }

    // Actualizar Paciente
    public void updatePatient(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID del paciente a actualizar: ");
            int id = read.nextInt();
            read.nextLine();
            System.out.println("Dato a cambiar:\n- nombre (n)\n- apellidos(a)\n- telefono(t)");
            String dataInnitial = read.nextLine();
            String column = null, value = null;

            switch (dataInnitial) {
                case "n":
                    column = "nombre";
                    System.out.println("Nuevo nombre:");
                    value = read.nextLine();
                    break;

                case "a":
                    column = "apellidos";
                    System.out.println("Nuevos apellidos:");
                    value = read.nextLine();
                    break;

                case "t":
                    column = "telefono";
                    System.out.println("Nuevo telefono:");
                    value = read.nextLine();
                    break;

                default:
                    System.out.println("Opción no válida\n");
                    break;
            }

            String sql = "UPDATE pacientes SET " + column + " = ? WHERE id_paciente = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, value);
            ps.setInt(2, id);
            ps.executeUpdate();

            System.out.println("Paciente actualizado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al actualizar paciente: " + e.getMessage() + "\n");
        }
    }

    // Eliminar Paciente
    public void deletePatient(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID del paciente a eliminar: ");
            int id = read.nextInt();

            String sql = "DELETE FROM pacientes WHERE id_paciente = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();
            System.out.println("Paciente eliminado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al eliminar paciente: " + e.getMessage() + "\n");
        }
    }

    // Insertar Médico
    public void insertDoctor(Scanner read) {
        try {
            read.nextLine();
            System.out.println("Nombre: ");
            String name = read.nextLine();
            System.out.println("Apellidos: ");
            String surname = read.nextLine();
            System.out.println("Especialidad: ");
            String specialty = read.nextLine();
            System.out.println("Teléfono: ");
            String phone = read.nextLine();
            System.out.println("Fecha de alta (YYYY-MM-DD): ");
            String dateAux = read.nextLine();
            java.sql.Date date = java.sql.Date.valueOf(dateAux);

            String sql = "INSERT INTO medicos (nombre, apellidos, especialidad, telefono, fecha_alta) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, surname);
            ps.setString(3, specialty);
            ps.setString(4, phone);
            ps.setDate(5, date);
            ps.executeUpdate();

            System.out.println("Médico insertado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al insertar médico: " + e.getMessage() + "\n");
        }
    }

    // Actualizar Médico
    public void updateDoctor(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID del médico a actualizar: ");
            int id = read.nextInt();
            read.nextLine();
            System.out.println("Dato a cambiar:\n" +
                    "- nombre (n)\n- apellidos (a)\n- especialidad (e)\n" +
                    "- telefono (t)\n- fecha de alta (f)");
            String dataInnitial = read.nextLine();
            String column = null, value = null;
            java.sql.Date dateValue = null;

            switch (dataInnitial) {
                case "n":
                    column = "nombre";
                    System.out.println("Nuevo nombre: ");
                    value = read.nextLine();
                    break;

                case "a":
                    column = "apellidos";
                    System.out.println("Nuevos apellidos: ");
                    value = read.nextLine();
                    break;

                case "e":
                    column = "especialidad";
                    System.out.println("Nueva especialidad: ");
                    value = read.nextLine();
                    break;

                case "t":
                    column = "telefono";
                    System.out.println("Nuevo teléfono: ");
                    value = read.nextLine();
                    break;

                case "f":
                    column = "fecha_alta";
                    System.out.println("Nueva fecha de alta (YYYY-MM-DD): ");
                    value = read.nextLine();
                    dateValue = java.sql.Date.valueOf(value);
                    break;

                default:
                    System.out.println("Opción no válida\n");
                    break;
            }

            String sql = "UPDATE medicos SET " + column + " = ? WHERE id_medico = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            if ("fecha_alta".equals(column)) {
                ps.setDate(1, dateValue);
            } else {
                ps.setString(1, value);
            }
            ps.setInt(2, id);
            ps.executeUpdate();

            System.out.println("Médico actualizado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al actualizar médico: " + e.getMessage() + "\n");
        }
    }

    // Eliminar Médico
    public void deleteDoctor(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID del médico a eliminar: ");
            int id = read.nextInt();
            read.nextLine();

            String sql = "DELETE FROM medicos WHERE id_medico = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();

            System.out.println("Médico eliminado correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al eliminar médico: " + e.getMessage() + "\n");
        }
    }

    // Insertar Cita
    public void insertAppointment(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID del paciente: ");
            int idPatient = read.nextInt();
            read.nextLine();
            System.out.println("ID del médico: ");
            int idDoctor = read.nextInt();
            read.nextLine();
            System.out.println("Fecha de la cita (YYYY-MM-DD HH:MM:SS): ");
            String dateStr = read.nextLine();
            java.sql.Timestamp date = java.sql.Timestamp.valueOf(dateStr);
            System.out.println("Motivo: ");
            String reason = read.nextLine();
            System.out.println("Estado: ");
            String state = read.nextLine();

            String sql = "INSERT INTO citas (id_paciente, id_medico, fecha_cita, motivo, estado) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, idPatient);
            ps.setInt(2, idDoctor);
            ps.setTimestamp(3, date);
            ps.setString(4, reason);
            ps.setString(5, state);
            ps.executeUpdate();

            System.out.println("Cita insertada correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al insertar cita: " + e.getMessage() + "\n");
        }
    }

    // Actualizar Cita
    public void updateAppointment(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID de la cita a actualizar: ");
            int id = read.nextInt();
            read.nextLine();
            System.out.println("Dato a cambiar:\n- paciente (p)\n- médico (m)\n" +
                    "- fecha (f)\n- motivo (r)\n- estado (e)");
            String option = read.nextLine();
            String column = null, value = null;
            java.sql.Timestamp dateValue = null;
            int intValue = 0;

            switch (option) {
                case "p":
                    column = "id_paciente";
                    System.out.println("Nuevo ID de paciente: ");
                    value = read.nextLine();
                    intValue = Integer.parseInt(value);
                    break;

                case "m":
                    column = "id_medico";
                    System.out.println("Nuevo ID de médico: ");
                    value = read.nextLine();
                    intValue = Integer.parseInt(value);
                    break;

                case "f":
                    column = "fecha_cita";
                    System.out.println("Nueva fecha (YYYY-MM-DD HH:MM:SS): ");
                    value = read.nextLine();
                    dateValue = java.sql.Timestamp.valueOf(value);
                    break;

                case "r":
                    column = "motivo";
                    System.out.println("Nuevo motivo: ");
                    value = read.nextLine();
                    break;

                case "e":
                    column = "estado";
                    System.out.println("Nuevo estado: ");
                    value = read.nextLine();
                    break;

                default:
                    System.out.println("Opción no válida\n");
                    return;
            }

            String sql = "UPDATE citas SET " + column + " = ? WHERE id_cita = ?";
            PreparedStatement ps = connection.prepareStatement(sql);

            if (column.equals("fecha_cita")) {
                ps.setTimestamp(1, dateValue);
            } else if (column.equals("id_paciente") || column.equals("id_medico")) {
                ps.setInt(1, intValue);
            } else {
                ps.setString(1, value);
            }

            ps.setInt(2, id);
            ps.executeUpdate();

            System.out.println("Cita actualizada correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al actualizar cita: " + e.getMessage() + "\n");
        }
    }

    // Eliminar Cita
    public void deleteAppointment(Scanner read) {
        try {
            read.nextLine();
            System.out.println("ID de la cita a eliminar: ");
            int id = read.nextInt();
            read.nextLine();

            String sql = "DELETE FROM citas WHERE id_cita = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();

            System.out.println("Cita eliminada correctamente\n");

            ps.close();
        } catch (SQLException e) {
            System.out.println("Error al eliminar cita: " + e.getMessage() + "\n");
        }
    }

    // Alta paciente + primera cita
    public void insertPatientWithAppointment(Scanner read) {
        try {
            connection.setAutoCommit(false);

            read.nextLine();
            System.out.println("Nombre del paciente:");
            String name = read.nextLine();
            System.out.println("Apellidos:");
            String surname = read.nextLine();
            System.out.println("Teléfono:");
            String phone = read.nextLine();

            // Insertar paciente
            String sql = "INSERT INTO pacientes (nombre, apellidos, telefono) VALUES (?, ?, ?)";
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, surname);
            ps.setString(3, phone);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            int idPatient = rs.getInt(1);

            System.out.println("ID del médico:");
            int idDoctor = read.nextInt();
            read.nextLine();
            System.out.println("Fecha de la cita (YYYY-MM-DD HH:MM:SS):");
            String dateStr = read.nextLine();
            java.sql.Timestamp date = java.sql.Timestamp.valueOf(dateStr);
            System.out.println("Motivo:");
            String reason = read.nextLine();
            System.out.println("Estado:");
            String state = read.nextLine();

            // Insertar cita
            sql = "INSERT INTO citas (id_paciente, id_medico, fecha_cita, motivo, estado) VALUES (?, ?, ?, ?, ?)";
            ps = connection.prepareStatement(sql);
            ps.setInt(1, idPatient);
            ps.setInt(2, idDoctor);
            ps.setTimestamp(3, date);
            ps.setString(4, reason);
            ps.setString(5, state);
            ps.executeUpdate();

            connection.commit();
            System.out.println("Paciente y cita creados correctamente\n");

            ps.close();
            rs.close();
        } catch (SQLException e) {
            try {
                connection.rollback();
                System.out.println("Error, transacción revertida: " + e.getMessage() + "\n");
            } catch (SQLException e2) {
                System.out.println("Error al revertir transacción: " + e2.getMessage() + "\n");
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Eliminar médico + sus citas
    public void deleteDoctorWithAppointments(Scanner read) {
        try {
            connection.setAutoCommit(false);

            read.nextLine();
            System.out.println("ID del médico a eliminar:");
            int idDoctor = read.nextInt();
            read.nextLine();

            // Eliminar citas del médico
            String sql = "DELETE FROM citas WHERE id_medico = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, idDoctor);
            int citasEliminadas = ps.executeUpdate();

            // Eliminar al médico
            sql = "DELETE FROM medicos WHERE id_medico = ?";
            ps = connection.prepareStatement(sql);
            ps.setInt(1, idDoctor);
            ps.executeUpdate();

            connection.commit();
            System.out.println("Médico eliminado correctamente (" + citasEliminadas + " citas también eliminadas)\n");

            ps.close();
        } catch (SQLException e) {
            try {
                connection.rollback();
                System.out.println("Error, transacción revertida: " + e.getMessage() + "\n");
            } catch (SQLException e2) {
                System.out.println("Error al revertir transacción: " + e2.getMessage() + "\n");
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Eliminar paciente + sus citas
    public void deletePatientWithAppointments(Scanner read) {
        try {
            connection.setAutoCommit(false);

            read.nextLine();
            System.out.println("ID del paciente a eliminar:");
            int idPatient = read.nextInt();
            read.nextLine();

            // Eliminar citas del paciente
            String sql = "DELETE FROM citas WHERE id_paciente = ?";
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, idPatient);
            int citasEliminadas = ps.executeUpdate();

            // Eliminar al paciente
            sql = "DELETE FROM pacientes WHERE id_paciente = ?";
            ps = connection.prepareStatement(sql);
            ps.setInt(1, idPatient);
            ps.executeUpdate();

            connection.commit();
            System.out.println("Paciente eliminado correctamente (" + citasEliminadas + " citas también eliminadas)\n");

            ps.close();
        } catch (SQLException e) {
            try {
                connection.rollback();
                System.out.println("Error, transacción revertida: " + e.getMessage() + "\n");
            } catch (SQLException e2) {
                System.out.println("Error al revertir transacción: " + e2.getMessage() + "\n");
            }
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    // Actualizar citas a otro médico
    public void giveDoctorVacation(Scanner read) {
        try {
            // Asignar médicos
            read.nextLine();
            System.out.println("ID del médico que se va de vacaciones:");
            int idDoctor = read.nextInt();
            read.nextLine();
            System.out.println("ID del médico sustituto:");
            int idSubstitute = read.nextInt();
            read.nextLine();

            // Llamar a procedimiento
            String sql = "{CALL DarVacacionesMedico(?, ?)}";
            CallableStatement cs = connection.prepareCall(sql);
            cs.setInt(1, idDoctor);
            cs.setInt(2, idSubstitute);
            cs.execute();

            System.out.println("Procedimiento ejecutado: Citas reasignadas correctamente\n");

            cs.close();
        } catch (SQLException e) {
            System.out.println("Error al ejecutar el procedimiento DarVacaciones: " + e.getMessage() + "\n");
        }
    }

    // Actualizar citas por fecha
    public void doctorAbsence(Scanner read) {
        try {
            // Pedir datos al usuario
            read.nextLine();
            System.out.println("ID del médico ausente:");
            int idDoctor = read.nextInt();
            read.nextLine();

            System.out.println("Fecha de inicio de ausencia (YYYY-MM-DD HH:MM:SS):");
            String dateIS = read.nextLine();
            java.sql.Timestamp dateI = java.sql.Timestamp.valueOf(dateIS);

            System.out.println("Fecha de fin de ausencia (YYYY-MM-DD HH:MM:SS):");
            String dateES = read.nextLine();
            java.sql.Timestamp dateE = java.sql.Timestamp.valueOf(dateES);

            System.out.println("ID del médico sustituto:");
            int idSust = read.nextInt();
            read.nextLine();

            // Llamar al procedimiento
            String sql = "{CALL AusenciaMedico(?, ?, ?, ?)}";
            CallableStatement cs = connection.prepareCall(sql);
            cs.setInt(1, idDoctor);
            cs.setTimestamp(2, dateI);
            cs.setTimestamp(3, dateE);
            cs.setInt(4, idSust);

            cs.execute();

            System.out.println("Procedimiento ejecutado: Citas actualizadas correctamente\n");

            cs.close();
        } catch (SQLException e) {
            System.out.println("Error al ejecutar el procedimiento AusenciaMedico: " + e.getMessage() + "\n");
        } catch (IllegalArgumentException e) {
            System.out.println("Formato de fecha incorrecto. Use YYYY-MM-DD HH:MM:SS\n");
        }
    }
}
