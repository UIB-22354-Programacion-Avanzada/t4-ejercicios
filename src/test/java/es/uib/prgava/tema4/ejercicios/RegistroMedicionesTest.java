// RegistroMedicionesTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.filas;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.numero;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.3.3: RegistroMediciones. */
class RegistroMedicionesTest {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 11, 21, 9, 0);

    /** Cuenta las llamadas que interesan a una conexión y a las sentencias preparadas que crea. */
    private static final class Espia {
        final AtomicInteger preparadas = new AtomicInteger();
        final AtomicInteger anadidas = new AtomicInteger();
        final AtomicInteger lotes = new AtomicInteger();
        final AtomicInteger sueltas = new AtomicInteger();

        Connection envolver(Connection real) {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, metodo, argumentos) -> {
                        Object resultado = invocar(real, metodo, argumentos);
                        if (metodo.getName().equals("prepareStatement")) {
                            preparadas.incrementAndGet();
                            return envolver((PreparedStatement) resultado);
                        }
                        return resultado;
                    });
        }

        private PreparedStatement envolver(PreparedStatement real) {
            return (PreparedStatement) Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                    new Class<?>[] {PreparedStatement.class}, (proxy, metodo, argumentos) -> {
                        switch (metodo.getName()) {
                            case "addBatch" -> anadidas.incrementAndGet();
                            case "executeBatch" -> lotes.incrementAndGet();
                            case "executeUpdate", "execute" -> sueltas.incrementAndGet();
                            default -> { }
                        }
                        return invocar(real, metodo, argumentos);
                    });
        }

        private static Object invocar(Object real, java.lang.reflect.Method metodo, Object[] argumentos)
                throws Throwable {
            try {
                return metodo.invoke(real, argumentos);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    @Test
    void insertaUnaMedicionPorMinuto() throws SQLException {
        try (Connection conexion = nueva("red")) {
            int filas = RegistroMediciones.registrar(conexion, 2, INICIO, List.of(1, 2, 3));
            assertEquals(3, filas);
            assertEquals(List.of(
                    List.of("2026-11-21 09:00:00", "1"),
                    List.of("2026-11-21 09:01:00", "2"),
                    List.of("2026-11-21 09:02:00", "3")),
                    filas(conexion, "SELECT instante, latencia_ms FROM mediciones WHERE equipo_id = 2 ORDER BY instante"));
            assertEquals(15, numero(conexion, "SELECT COUNT(*) FROM mediciones"), "las 12 del script y las 3 nuevas");
        }
    }

    @Test
    void unaLatenciaNullSeGuardaComoNull() throws SQLException {
        try (Connection conexion = nueva("red")) {
            RegistroMediciones.registrar(conexion, 2, INICIO, Arrays.asList(5, null, 7, null));
            assertEquals(4, numero(conexion, "SELECT COUNT(*) FROM mediciones WHERE equipo_id = 2"));
            assertEquals(2, numero(conexion, "SELECT COUNT(latencia_ms) FROM mediciones WHERE equipo_id = 2"),
                    "las dos sin respuesta deben quedar a NULL, y no a cero");
        }
    }

    @Test
    void lasInsertaEnUnSoloLote() throws SQLException {
        Espia espia = new Espia();
        try (Connection conexion = espia.envolver(nueva("red"))) {
            RegistroMediciones.registrar(conexion, 2, INICIO, List.of(1, 2, 3, 4, 5));
        }
        assertEquals(1, espia.preparadas.get(), "una sola sentencia preparada, reutilizada para todas las filas");
        assertEquals(5, espia.anadidas.get(), "un addBatch por medición");
        assertEquals(1, espia.lotes.get(), "un solo executeBatch al final");
        assertEquals(0, espia.sueltas.get(), "ninguna fila insertada suelta, con executeUpdate");
    }

    @Test
    void conLaListaVaciaNoHaceNada() throws SQLException {
        Espia espia = new Espia();
        try (Connection conexion = espia.envolver(nueva("red"))) {
            assertEquals(0, RegistroMediciones.registrar(conexion, 2, INICIO, List.of()));
            assertEquals(12, numero(conexion, "SELECT COUNT(*) FROM mediciones"));
        }
        assertEquals(0, espia.lotes.get(), "sin mediciones no hay lote que ejecutar");
    }
}
