package comedor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Menú principal del sistema de control del comedor. */
public class Main {
    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        try (Comedor comedor = new Comedor("comedor.odb", 30)) {
            int opcion = -1;
            do {
                System.out.println("\n========================================");
                System.out.println("    COMEDOR UNIVERSITARIO - UNH");
                System.out.println("========================================");
                System.out.println("1. Registrar estudiante");
                System.out.println("2. Listar estudiantes");
                System.out.println("3. Reservar comida");
                System.out.println("4. Consultar cupos");
                System.out.println("5. Listar reservas");
                System.out.println("6. Registrar atención");
                System.out.println("7. Cancelar reserva");
                System.out.println("0. Salir");
                System.out.print("Elige una opción: ");
                try {
                    opcion = Integer.parseInt(entrada.nextLine().trim());
                    switch (opcion) {
                        case 1:
                            comedor.registrar(leer(entrada, "Código: "), leer(entrada, "Nombre: "));
                            System.out.println("Estudiante registrado.");
                            break;
                        case 2:
                            System.out.println("ESTUDIANTES");
                            if (comedor.listarEstudiantes().isEmpty()) System.out.println("Sin estudiantes.");
                            for (Estudiante estudiante : comedor.listarEstudiantes())
                                System.out.println(estudiante);
                            break;
                        case 3:
                            comedor.reservar(leer(entrada, "Código: "), fecha(entrada), comida(entrada));
                            System.out.println("Reserva registrada.");
                            break;
                        case 4:
                            System.out.println("Cupos disponibles: " +
                                     comedor.cuposDisponibles(fecha(entrada), comida(entrada)) + " de 30");
                            break;
                        case 5:
                            System.out.println("RESERVAS");
                            if (comedor.listarReservas().isEmpty()) System.out.println("Sin reservas.");
                            for (Reserva reserva : comedor.listarReservas())
                                System.out.println(reserva);
                            break;
                        case 6:
                            comedor.atender(leer(entrada, "Código: "), fecha(entrada), comida(entrada));
                            System.out.println("Comida entregada.");
                            break;
                        case 7:
                            comedor.cancelar(leer(entrada, "Código: "), fecha(entrada), comida(entrada));
                            System.out.println("Reserva cancelada.");
                            break;
                        case 0:
                            System.out.println("Datos guardados. Hasta pronto.");
                            break;
                        default:
                            System.out.println("Opción no válida.");
                    }
                } catch (DateTimeParseException e) {
                    System.out.println("Fecha inválida. Usa AAAA-MM-DD.");
                } catch (NumberFormatException e) {
                    System.out.println("Escribe un número de opción válido.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            } while (opcion != 0);
        }
        entrada.close();
    }

    private static String leer(Scanner entrada, String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().trim();
    }

    private static String fecha(Scanner entrada) {
        String fecha = leer(entrada, "Fecha (AAAA-MM-DD, Enter para hoy): ");
        return fecha.isEmpty() ? LocalDate.now().toString() : fecha;
    }

    private static String comida(Scanner entrada) {
        String numero = leer(entrada, "1. Desayuno  2. Almuerzo  3. Cena: ");
        switch (numero) {
            case "1": return "DESAYUNO";
            case "2": return "ALMUERZO";
            case "3": return "CENA";
            default: throw new IllegalArgumentException("Tipo de comida no válido.");
        }
    }
}
