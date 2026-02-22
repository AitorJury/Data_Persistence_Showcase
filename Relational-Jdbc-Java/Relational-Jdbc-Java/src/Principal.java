import java.util.Scanner;

public class Principal {
    public static void main(String[] args) {
        ConexionBD connection = new ConexionBD();
        Scanner read = new Scanner(System.in);
        int option;

        do {
            System.out.println("\n----------    MENÚ PRINCIPAL    ----------");
            System.out.println("1. Conectar a la base de datos");
            System.out.println("2. Mostrar metadatos");
            System.out.println("3. Ver tabla");
            System.out.println("4. Modificar dato");
            System.out.println("5. Hacer transacción");
            System.out.println("6. Desconectar y salir");
            System.out.println("Seleccione una opción:");
            option = read.nextInt();
            System.out.println();

            switch (option) {
                case 1:
                    connection.openConnection();
                    System.out.println();
                    break;

                case 2:
                    connection.showMetadata();
                    System.out.println();
                    break;

                case 3:
                    showTables(connection, read);
                    System.out.println();
                    break;

                case 4:
                    modifyData(connection, read);
                    System.out.println();
                    break;

                case 5:
                    makeTransaction(connection, read);
                    System.out.println();
                    break;

                case 6:
                    connection.closeConnection();
                    System.out.println();
                    break;

                default:
                    System.out.println("Opción no válida. Intente de nuevo\n");
                    break;
            }
        } while (option != 6);

        read.close();
    }

    private static void showTables(ConexionBD connection, Scanner read) {
        System.out.println("\n----------    VER TABLA    ----------");
        System.out.println("1. Ver tabla de pacientes");
        System.out.println("2. Ver tabla de médicos");
        System.out.println("3. Ver tabla de citas");
        System.out.println("4. Cancelar operación");
        System.out.println("Seleccione una opción:");
        int option = read.nextInt();
        System.out.println();

        switch (option) {
            case 1:
                connection.showPatients();
                System.out.println();
                break;

            case 2:
                connection.showDoctors();
                System.out.println();
                break;

            case 3:
                connection.showAppointments();
                System.out.println();
                break;

            case 4:
                System.out.println("Operación cancelada.\n");
                break;

            default:
                System.out.println("Opción no válida. Intente de nuevo\n");
                break;
        }
    }

    private static void modifyData(ConexionBD connection, Scanner read) {
        int optionTable, optionType;
        System.out.println("\n----------    MODIFICAR DATOS    ----------");
        System.out.println("1. Modificar datos de tabla de pacientes");
        System.out.println("2. Modificar datos de tabla de médicos");
        System.out.println("3. Modificar datos de tabla de citas");
        System.out.println("4. Cancelar operación");
        System.out.println("Seleccione una opción:");
        optionTable = read.nextInt();
        System.out.println();

        switch (optionTable) {
            case 1:
            case 2:
            case 3:
                System.out.println("\n----------    MODIFICAR DATOS    ----------");
                System.out.println("1. Insertar dato");
                System.out.println("2. Actualizar dato");
                System.out.println("3. Eliminar dato");
                System.out.println("4. Cancelar operación");
                System.out.println("Seleccione una opción:");
                optionType = read.nextInt();
                System.out.println();

                switch (optionType) {
                    case 1:
                    case 2:
                    case 3:
                        modifyMethod(connection, read, optionTable, optionType);
                        System.out.println();
                        break;

                    case 4:
                        System.out.println("Operación cancelada\n");
                        break;

                    default:
                        System.out.println("Opción no válida\n");
                        break;
                }
                break;

            case 4:
                System.out.println("Operación cancelada\n");
                break;

            default:
                System.out.println("Opción no válida\n");
                break;
        }
    }

    private static void modifyMethod(ConexionBD connection, Scanner read, int optionTable, int optionType) {
        switch (optionTable) {
            case 1:
                switch (optionType) {
                    case 1:
                        connection.insertPatient(read);
                        break;
                    case 2:
                        connection.updatePatient(read);
                        break;
                    case 3:
                        connection.deletePatient(read);
                        break;
                }
                break;

            case 2:
                switch (optionType) {
                    case 1:
                        connection.insertDoctor(read);
                        break;
                    case 2:
                        connection.updateDoctor(read);
                        break;
                    case 3:
                        connection.deleteDoctor(read);
                        break;
                }
                break;

            case 3:
                switch (optionType) {
                    case 1:
                        connection.insertAppointment(read);
                        break;
                    case 2:
                        connection.updateAppointment(read);
                        break;
                    case 3:
                        connection.deleteAppointment(read);
                        break;
                }
                break;
        }
    }

    private static void makeTransaction(ConexionBD connection, Scanner read) {
        System.out.println("\n----------    HACER TRANSACCIÓN / PROCEDIMIENTO    ----------");
        System.out
                .println("1. (Transacción) Alta paciente (crear paciente) y dar primera cita (crear cita con médico)");
        System.out.println("2. (Transacción) Despedir médico (eliminar médico y citas que le tengan como médico)");
        System.out.println(
                "3. (Transacción) Dar de baja a paciente (eliminar paciente y citas que le tengan como paciente)");
        System.out.println("4. (Procedimiento) Dar vacaciones a médico (actualizar citas con es médico y dar a otro)");
        System.out.println("5. (Procedimiento) Ausencia de médico (actualizar citas por fecha)");
        System.out.println("6. Cancelar operación");
        System.out.println("Seleccione una opción:");
        int option = read.nextInt();
        System.out.println();

        switch (option) {
            case 1:
                connection.insertPatientWithAppointment(read);
                System.out.println();
                break;

            case 2:
                connection.deleteDoctorWithAppointments(read);
                System.out.println();
                break;

            case 3:
                connection.deletePatientWithAppointments(read);
                System.out.println();
                break;

            case 4:
                connection.giveDoctorVacation(read);
                System.out.println();
                break;

            case 5:
                connection.doctorAbsence(read);
                System.out.println();
                break;

            case 6:
                System.out.println("Operación cancelada.\n");
                break;

            default:
                System.out.println("Opción no válida. Intente de nuevo\n");
                break;
        }
    }
}
