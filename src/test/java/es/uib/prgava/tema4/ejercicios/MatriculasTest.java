// MatriculasTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.consultar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.ejecutar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.numero;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.tieneColumna;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.1.2: las matrículas normalizadas, en ejercicios/4.1.2-matriculas.sql y 4.1.2-plano.sql. */
class MatriculasTest {

    private static final List<List<String>> PLANO = List.of(
            List.of("Ana Ruiz", "ana.ruiz@example.org", "Programación Avanzada", "22354", "Lluís Serra", "8.5"),
            List.of("Ana Ruiz", "ana.ruiz@example.org", "Redes de Ordenadores", "22356", "Marta Pons", "6.0"),
            List.of("Joan Vidal", "joan.vidal@example.org", "Redes de Ordenadores", "22356", "Marta Pons", "7.0"),
            List.of("Pau Ferrer", "pau.ferrer@example.org", "Programación Avanzada", "22354", "Lluís Serra", "5.5"));

    private static Connection conDatos() throws SQLException {
        Connection conexion = nueva(null);
        ejecutar(conexion, "4.1.2-matriculas.sql");
        return conexion;
    }

    /** Compara dos tablas; la última columna, la nota, como número, para que 6.0 y 6.00 sean lo mismo. */
    private static void mismasFilas(List<List<String>> esperadas, List<List<String>> obtenidas) {
        assertEquals(esperadas.size(), obtenidas.size(), "número de filas de la tabla reconstruida");
        for (int i = 0; i < esperadas.size(); i++) {
            List<String> esperada = esperadas.get(i);
            List<String> obtenida = obtenidas.get(i);
            assertEquals(esperada.size(), obtenida.size(), "número de columnas de la fila " + (i + 1));
            assertEquals(esperada.subList(0, 5), obtenida.subList(0, 5), "fila " + (i + 1));
            assertEquals(Double.parseDouble(esperada.get(5)), Double.parseDouble(obtenida.get(5)), 1e-9,
                    "nota de la fila " + (i + 1));
        }
    }

    @Test
    void cadaHechoEnLaTablaDeLaCosaALaQuePertenece() throws SQLException {
        try (Connection conexion = conDatos()) {
            assertTrue(tieneColumna(conexion, "alumnos", "email"), "el correo es un hecho del alumno");
            assertTrue(tieneColumna(conexion, "asignaturas", "profesor"), "el profesor es un hecho de la asignatura");
            assertTrue(tieneColumna(conexion, "matriculas", "nota"), "la nota es un hecho de la matrícula");
            assertTrue(tieneColumna(conexion, "matriculas", "alumno_id"), "falta matriculas.alumno_id");
            assertTrue(tieneColumna(conexion, "matriculas", "asignatura_id"), "falta matriculas.asignatura_id");
            assertFalse(tieneColumna(conexion, "matriculas", "email"), "el correo no es un hecho de la matrícula");
            assertFalse(tieneColumna(conexion, "matriculas", "profesor"), "el profesor no es un hecho de la matrícula");
            assertFalse(tieneColumna(conexion, "alumnos", "nota"), "la nota no es un hecho del alumno");
        }
    }

    @Test
    void nadaSeGuardaDosVeces() throws SQLException {
        try (Connection conexion = conDatos()) {
            assertEquals(3, numero(conexion, "SELECT COUNT(*) FROM alumnos"), "hay tres alumnos, no cuatro filas de alumnos");
            assertEquals(2, numero(conexion, "SELECT COUNT(*) FROM asignaturas"), "hay dos asignaturas");
            assertEquals(4, numero(conexion, "SELECT COUNT(*) FROM matriculas"), "hay cuatro matrículas");
        }
    }

    @Test
    void laConsultaDevuelveLaTablaDePartida() throws SQLException {
        try (Connection conexion = conDatos()) {
            mismasFilas(PLANO, consultar(conexion, "4.1.2-plano.sql"));
        }
    }

    @Test
    void cambiarUnCorreoEsCambiarUnaFila() throws SQLException {
        try (Connection conexion = conDatos(); Statement sentencia = conexion.createStatement()) {
            int cambiadas = sentencia.executeUpdate(
                    "UPDATE alumnos SET email = 'ana@example.org' WHERE nombre = 'Ana Ruiz'");
            assertEquals(1, cambiadas, "el correo de Ana debe estar escrito una sola vez");
            List<List<String>> plano = consultar(conexion, "4.1.2-plano.sql");
            assertEquals("ana@example.org", plano.get(0).get(1));
            assertEquals("ana@example.org", plano.get(1).get(1), "las dos matrículas de Ana ven el correo nuevo");
        }
    }

    @Test
    void borrarUnaMatriculaNoBorraLaAsignatura() throws SQLException {
        try (Connection conexion = conDatos(); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("DELETE FROM matriculas WHERE nota = 7.0");
            assertEquals(2, numero(conexion, "SELECT COUNT(*) FROM asignaturas"),
                    "sin la matrícula de Joan, la base de datos sigue sabiendo que Redes existe y quién la da");
            assertEquals(3, numero(conexion, "SELECT COUNT(*) FROM alumnos"));
        }
    }
}
