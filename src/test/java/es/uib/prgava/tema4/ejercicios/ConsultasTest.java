// ConsultasTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.consultar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.2.2: cuatro consultas, en ejercicios/4.2.2a.sql a 4.2.2d.sql. */
class ConsultasTest {

    @Test
    void a_librosDelSigloXXConEjemplares() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertEquals(List.of(
                    List.of("Ficciones", "1944"),
                    List.of("Nada", "1945"),
                    List.of("La ciudad de los prodigios", "1986"),
                    List.of("Paula", "1994")),
                    consultar(conexion, "4.2.2a.sql"));
        }
    }

    @Test
    void a_losExtremosDelIntervaloCuentan() throws SQLException {
        try (Connection conexion = nueva("biblioteca"); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("UPDATE libros SET anio = 1940 WHERE titulo = 'Ficciones'");
            sentencia.executeUpdate("UPDATE libros SET anio = 1999 WHERE titulo = 'Paula'");
            List<List<String>> filas = consultar(conexion, "4.2.2a.sql");
            assertEquals(List.of("Ficciones", "1940"), filas.get(0), "1940 está dentro del intervalo");
            assertEquals(List.of("Paula", "1999"), filas.get(filas.size() - 1), "1999 está dentro del intervalo");
        }
    }

    @Test
    void b_ejemplaresPrestados() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            assertEquals(List.of(List.of("4")), consultar(conexion, "4.2.2b.sql"));
        }
    }

    @Test
    void b_seCalculaConLasColumnasYNoSeEscribe() throws SQLException {
        try (Connection conexion = nueva("biblioteca"); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate("UPDATE libros SET disponibles = 0 WHERE titulo = 'Paula'");
            assertEquals(List.of(List.of("6")), consultar(conexion, "4.2.2b.sql"),
                    "con los dos ejemplares de Paula fuera, son 6");
        }
    }

    @Test
    void c_equiposConLatenciaMaximaAlta() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertEquals(List.of(List.of("3", "48"), List.of("4", "31")), consultar(conexion, "4.2.2c.sql"));
        }
    }

    @Test
    void d_medidasYPerdidas() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertEquals(List.of(List.of("12", "2")), consultar(conexion, "4.2.2d.sql"));
        }
    }
}
