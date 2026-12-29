package comedor;

/** Registra una comida reservada por un estudiante en una fecha. */
public class Reserva {
    private String codigo;
    private String fecha;
    private String comida;
    private boolean atendido;

    public Reserva(String codigo, String fecha, String comida) {
        this.codigo = codigo;
        this.fecha = fecha;
        this.comida = comida;
        this.atendido = false;
    }

    public String getCodigo() { return codigo; }
    public String getFecha() { return fecha; }
    public String getComida() { return comida; }
    public boolean isAtendido() { return atendido; }
    public void atender() { atendido = true; }

    @Override
    public String toString() {
        return codigo + " | " + fecha + " | " + comida + " | "
                + (atendido ? "ATENDIDO" : "PENDIENTE");
    }
}
