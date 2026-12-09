// DevolucionesTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.filas;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.numero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.3.4: Devoluciones. */
class DevolucionesTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 25);

    private static List<List<String>> devolucion(Connection conexion, int prestamo) throws SQLException {
        return filas(conexion, "SELECT fecha_devolucion FROM prestamos WHERE id = " + prestamo);
    }

    @Test
    void anotaLaDevolucionYReponeElEjemplar() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            Devoluciones.devolver(conexion, 5, HOY);              // Marta Vidal, Eva Luna
            assertEquals(List.of(List.of("2026-11-25")), devolucion(conexion, 5));
            assertEquals(1, numero(conexion, "SELECT disponibles FROM libros WHERE id = 4"));
            assertTrue(conexion.getAutoCommit(), "al terminar, la conexión vuelve al modo autocommit");
        }
    }

    @Test
    void unPrestamoYaDevueltoNoSeDevuelveOtraVez() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertThrows(IllegalStateException.class, () -> Devoluciones.devolver(conexion, 4, HOY));
            assertEquals(List.of(List.of("2026-09-20")), devolucion(conexion, 4), "no se cambia la fecha");
            assertEquals(2, numero(conexion, "SELECT disponibles FROM libros WHERE id = 3"), "no se repone nada");
            assertTrue(conexion.getAutoCommit());
        }
    }

    @Test
    void unPrestamoQueNoExisteTampoco() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertThrows(IllegalStateException.class, () -> Devoluciones.devolver(conexion, 99, HOY));
            assertEquals(9, numero(conexion, "SELECT SUM(disponibles) FROM libros"), "no cambia ningún libro");
            assertTrue(conexion.getAutoCommit());
        }
    }

    @Test
    void siFallaReponerTampocoQuedaAnotada() throws SQLException {
        try (Connection conexion = nueva("biblioteca"); Statement sentencia = conexion.createStatement()) {
            // Se descuadra a propósito Ficciones: dos ejemplares, los dos disponibles, y uno prestado.
            sentencia.executeUpdate("UPDATE libros SET disponibles = 2 WHERE id = 1");
            SQLException e = assertThrows(SQLException.class, () -> Devoluciones.devolver(conexion, 1, HOY));
            assertTrue(e.getSQLState().startsWith("23"), "reponer un tercer ejemplar viola el CHECK de libros");
            assertEquals(List.of(List.of("null")), devolucion(conexion, 1),
                    "si no se pudo reponer el ejemplar, la devolución no debe quedar anotada: falta el rollback");
            assertTrue(conexion.getAutoCommit());
        }
    }

    @Test
    void unaFechaAnteriorAlPrestamoEsRechazada() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertThrows(SQLException.class, () -> Devoluciones.devolver(conexion, 5, LocalDate.of(2026, 10, 1)));
            assertEquals(List.of(List.of("null")), devolucion(conexion, 5));
            assertEquals(0, numero(conexion, "SELECT disponibles FROM libros WHERE id = 4"));
            assertTrue(conexion.getAutoCommit());
        }
    }

    @Test
    void devolverDosVecesElMismoPrestamoSoloReponeUnEjemplar() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            Devoluciones.devolver(conexion, 3, HOY);              // Pau Ferrer, Don Quijote
            assertThrows(IllegalStateException.class, () -> Devoluciones.devolver(conexion, 3, HOY));
            assertEquals(3, numero(conexion, "SELECT disponibles FROM libros WHERE id = 8"),
                    "el Quijote tenía 2 disponibles de 3: una devolución, no dos");
        }
    }
}
