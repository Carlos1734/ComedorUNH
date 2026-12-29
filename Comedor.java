package comedor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;
import org.neodatis.odb.Objects;

/** Aplica las reglas del comedor y guarda los objetos en NeoDatis. */
public class Comedor implements AutoCloseable {
    private final ODB base;
    private final int capacidad;

    /** Abre la base de datos e indica el número máximo de cupos por turno. */
    public Comedor(String archivo, int capacidad) {
        if (capacidad <= 0) throw new IllegalArgumentException("Capacidad no válida.");
        this.capacidad = capacidad;
        this.base = ODBFactory.open(archivo);
    }

    /** Devuelve los estudiantes guardados en una lista. */
    public ArrayList<Estudiante> listarEstudiantes() {
        ArrayList<Estudiante> lista = new ArrayList<>();
        Objects<Estudiante> objetos = base.getObjects(Estudiante.class);
        while (objetos.hasNext()) {
            lista.add(objetos.next());
        }
        return lista;
    }

    /** Devuelve las reservas guardadas en una lista. */
    public ArrayList<Reserva> listarReservas() {
        ArrayList<Reserva> lista = new ArrayList<>();
        Objects<Reserva> objetos = base.getObjects(Reserva.class);
        while (objetos.hasNext()) {
            lista.add(objetos.next());
        }
        return lista;
    }

    private Estudiante buscarEstudiante(String codigo) {
        for (Estudiante estudiante : listarEstudiantes()) {
            if (estudiante.getCodigo().equals(codigo)) {
                return estudiante;
            }
        }
        return null;
    }

    private Reserva buscarReserva(String codigo, String fecha, String comida) {
        for (Reserva reserva : listarReservas()) {
            if (reserva.getCodigo().equals(codigo) && reserva.getFecha().equals(fecha)
                    && reserva.getComida().equals(comida)) {
                return reserva;
            }
        }
        return null;
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        return texto.trim().toUpperCase(Locale.ROOT);
    }

    private String validarComida(String comida) {
        comida = normalizar(comida);
        if (!comida.equals("DESAYUNO") && !comida.equals("ALMUERZO") && !comida.equals("CENA"))
            throw new IllegalArgumentException("Comida no válida.");
        return comida;
    }

    /** Registra a un estudiante si su código aún no existe. */
    public void registrar(String codigo, String nombre) {
        codigo = normalizar(codigo);
        if (codigo.isEmpty() || nombre == null || nombre.trim().isEmpty())
            throw new IllegalArgumentException("Completa el código y el nombre.");
        if (buscarEstudiante(codigo) != null)
            throw new IllegalArgumentException("El estudiante ya está registrado.");
        base.store(new Estudiante(codigo, nombre.trim()));
        base.commit();
    }

    /** Cuenta los cupos libres para una fecha y una comida. */
    public int cuposDisponibles(String fecha, String comida) {
        fecha = LocalDate.parse(fecha).toString();
        comida = validarComida(comida);
        int usados = 0;
        for (Reserva reserva : listarReservas()) {
            if (reserva.getFecha().equals(fecha) && reserva.getComida().equals(comida)) {
                usados++;
            }
        }
        return Math.max(0, capacidad - usados);
    }

    /** Crea una reserva si el estudiante existe y queda un cupo. */
    public void reservar(String codigo, String fecha, String comida) {
        codigo = normalizar(codigo);
        LocalDate dia = LocalDate.parse(fecha);
        fecha = dia.toString();
        comida = validarComida(comida);
        if (dia.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("No se puede reservar una fecha pasada.");
        if (buscarEstudiante(codigo) == null)
            throw new IllegalArgumentException("El estudiante no está registrado.");
        if (buscarReserva(codigo, fecha, comida) != null)
            throw new IllegalArgumentException("Ya existe una reserva para esa comida.");
        if (cuposDisponibles(fecha, comida) == 0)
            throw new IllegalArgumentException("No hay cupos disponibles.");
        base.store(new Reserva(codigo, fecha, comida));
        base.commit();
    }

    /** Marca una reserva como atendida; evita registrar dos atenciones. */
    public void atender(String codigo, String fecha, String comida) {
        fecha = LocalDate.parse(fecha).toString();
        comida = validarComida(comida);
        if (!fecha.equals(LocalDate.now().toString()))
            throw new IllegalArgumentException("Solo se puede atender una reserva de hoy.");
        Reserva reserva = buscarReserva(normalizar(codigo), fecha, comida);
        if (reserva == null) throw new IllegalArgumentException("Reserva no encontrada.");
        if (reserva.isAtendido()) throw new IllegalArgumentException("La reserva ya fue atendida.");
        reserva.atender();
        base.store(reserva);
        base.commit();
    }

    /** Libera el cupo de una reserva pendiente. */
    public void cancelar(String codigo, String fecha, String comida) {
        fecha = LocalDate.parse(fecha).toString();
        comida = validarComida(comida);
        if (LocalDate.parse(fecha).isBefore(LocalDate.now()))
            throw new IllegalArgumentException("No se puede cancelar una fecha pasada.");
        Reserva reserva = buscarReserva(normalizar(codigo), fecha, comida);
        if (reserva == null) throw new IllegalArgumentException("Reserva no encontrada.");
        if (reserva.isAtendido()) throw new IllegalArgumentException("No se cancela una comida entregada.");
        base.delete(reserva);
        base.commit();
    }

    /** Cierra el archivo de base de datos. */
    @Override
    public void close() {
        base.close();
    }
}
