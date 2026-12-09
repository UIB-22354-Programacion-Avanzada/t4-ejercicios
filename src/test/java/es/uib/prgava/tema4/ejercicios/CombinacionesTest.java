// CombinacionesTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.consultar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.sentencias;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.2.3: cuatro consultas con JOIN, en ejercicios/4.2.3a.sql a 4.2.3d.sql. */
class CombinacionesTest {

    @Test
    void a_prestamosDevueltos() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertEquals(List.of(
                    List.of("Ana Ruiz", "Nada", "2026-08-30"),
                    List.of("Pau Ferrer", "Paula", "2026-09-20"),
                    List.of("Marta Vidal", "Ficciones", "2026-10-01")),
                    consultar(conexion, "4.2.3a.sql"));
        }
    }

    @Test
    void b_todosLosAutoresConSusLibros() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertEquals(List.of(
                    List.of("Isabel Allende", "2"),
                    List.of("Jorge Luis Borges", "2"),
                    List.of("Carmen Laforet", "1"),
                    List.of("Eduardo Mendoza", "1"),
                    List.of("Miguel de Cervantes", "1"),
                    List.of("Rosa Montero", "1"),
                    List.of("Almudena Grandes", "0")),
                    consultar(conexion, "4.2.3b.sql"));
        }
    }

    @Test
    void b_dosAutoresConElMismoNombreNoSeJuntan() throws SQLException {
        try (Connection conexion = nueva("biblioteca"); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("INSERT INTO autores (nombre, nacimiento) VALUES ('Rosa Montero', 1990)");
            List<List<String>> filas = consultar(conexion, "4.2.3b.sql");
            assertEquals(8, filas.size(), "hay dos autoras distintas que se llaman Rosa Montero: agrupa por id");
        }
    }

    @Test
    void c_sociosSinPrestamos() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertEquals(List.of(List.of("Joan Pons")), consultar(conexion, "4.2.3c.sql"));
            String sql = sentencias("4.2.3c.sql").get(0).toUpperCase();
            assertEquals(1, sql.split("SELECT", -1).length - 1,
                    "el enunciado pide resolverla con un LEFT JOIN, sin subconsultas");
        }
    }

    @Test
    void d_perdidasDeTodosLosEquipos() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertEquals(List.of(
                    List.of("ap-biblioteca", "2"),
                    List.of("router-central", "0"),
                    List.of("servidor-web", "0"),
                    List.of("switch-planta1", "0")),
                    consultar(conexion, "4.2.3d.sql"));
        }
    }
}
