package comedor;

import static org.junit.Assert.*;
import java.io.File;
import java.time.LocalDate;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/** Comprueba las reglas y la persistencia con una base temporal. */
public class ComedorTest {
    @Rule public TemporaryFolder carpeta = new TemporaryFolder();
    private Comedor comedor;
    private String archivo;
    private final String hoy = LocalDate.now().toString();

    @Before
    public void preparar() {
        archivo = new File(carpeta.getRoot(), "pruebas.odb").getPath();
        comedor = new Comedor(archivo, 2);
    }

    @After
    public void terminar() {
        if (comedor != null) comedor.close();
    }

    @Test
    public void registraEstudiante() {
        comedor.registrar("A001", "Estudiante de prueba");
        assertEquals(1, comedor.listarEstudiantes().size());
        assertEquals("A001", comedor.listarEstudiantes().get(0).getCodigo());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaCodigoDuplicado() {
        comedor.registrar("A001", "Prueba uno");
        comedor.registrar("a001", "Prueba dos");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaDatosVacios() {
        comedor.registrar("", "Prueba");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaEstudianteNoRegistrado() {
        comedor.reservar("A999", hoy, "ALMUERZO");
    }

    @Test
    public void reservaYReduceCupo() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        assertEquals(1, comedor.cuposDisponibles(hoy, "ALMUERZO"));
        assertEquals(2, comedor.cuposDisponibles(hoy, "CENA"));
        assertEquals(2, comedor.cuposDisponibles(LocalDate.now().plusDays(1).toString(), "ALMUERZO"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaReservaDuplicada() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.reservar("A001", hoy, "ALMUERZO");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaSinCupos() {
        comedor.registrar("A001", "Prueba uno");
        comedor.registrar("A002", "Prueba dos");
        comedor.registrar("A003", "Prueba tres");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.reservar("A002", hoy, "ALMUERZO");
        assertEquals(0, comedor.cuposDisponibles(hoy, "ALMUERZO"));
        comedor.reservar("A003", hoy, "ALMUERZO");
    }

    @Test
    public void atiendeReserva() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.atender("A001", hoy, "ALMUERZO");
        assertTrue(comedor.listarReservas().get(0).isAtendido());
        assertEquals(1, comedor.cuposDisponibles(hoy, "ALMUERZO"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaDobleAtencion() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.atender("A001", hoy, "ALMUERZO");
        comedor.atender("A001", hoy, "ALMUERZO");
    }

    @Test
    public void cancelarLiberaCupo() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "CENA");
        comedor.cancelar("A001", hoy, "CENA");
        assertEquals(2, comedor.cuposDisponibles(hoy, "CENA"));
        assertTrue(comedor.listarReservas().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void noCancelaComidaAtendida() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.atender("A001", hoy, "ALMUERZO");
        comedor.cancelar("A001", hoy, "ALMUERZO");
    }

    @Test
    public void conservaDatosAlReabrir() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "ALMUERZO");
        comedor.atender("A001", hoy, "ALMUERZO");
        comedor.close();
        comedor = null;
        comedor = new Comedor(archivo, 2);
        assertEquals(1, comedor.listarEstudiantes().size());
        assertEquals(1, comedor.listarReservas().size());
        assertTrue(comedor.listarReservas().get(0).isAtendido());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaFechaPasada() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", LocalDate.now().minusDays(1).toString(), "ALMUERZO");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaComidaInvalida() {
        comedor.registrar("A001", "Prueba");
        comedor.reservar("A001", hoy, "OTRA");
    }
}
