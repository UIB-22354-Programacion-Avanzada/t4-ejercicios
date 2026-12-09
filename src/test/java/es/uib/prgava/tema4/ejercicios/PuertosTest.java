// PuertosTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.aceptada;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.ejecutar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.filas;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.rechazada;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.2.1: la tabla de puertos, en ejercicios/4.2.1-puertos.sql, sobre red.sql. */
class PuertosTest {

    private static Connection conPuertos() throws SQLException {
        Connection conexion = nueva("red");
        ejecutar(conexion, "4.2.1-puertos.sql");
        return conexion;
    }

    private static String alta(int equipo, Object numero, Object velocidad, String descripcion) {
        return "INSERT INTO puertos (equipo_id, numero, velocidad_mbps, descripcion) VALUES ("
                + equipo + ", " + numero + ", " + velocidad + ", " + descripcion + ")";
    }

    @Test
    void tieneLasTresFilasDelEnunciado() throws SQLException {
        try (Connection conexion = conPuertos()) {
            assertEquals(List.of(
                    List.of("2", "1", "1000", "enlace con router-central"),
                    List.of("2", "2", "100", "null"),
                    List.of("2", "24", "1000", "ap-biblioteca")),
                    filas(conexion, "SELECT equipo_id, numero, velocidad_mbps, descripcion FROM puertos ORDER BY numero"));
        }
    }

    @Test
    void elGestorPoneElId() throws SQLException {
        try (Connection conexion = conPuertos()) {
            aceptada(conexion, alta(1, 1, 10000, "'uplink'"), "un puerto del router");
            assertEquals(List.of(List.of("4")), filas(conexion, "SELECT id FROM puertos WHERE equipo_id = 1"),
                    "el id lo genera el gestor: 1, 2, 3 para las tres primeras filas y 4 para esta");
        }
    }

    @Test
    void elNumeroVaDe1A48() throws SQLException {
        try (Connection conexion = conPuertos()) {
            rechazada(conexion, alta(2, 0, 1000, "NULL"), "el puerto 0 no existe");
            rechazada(conexion, alta(2, 49, 1000, "NULL"), "un switch de 48 puertos no tiene el 49");
            aceptada(conexion, alta(2, 48, 1000, "NULL"), "el 48 es el último puerto válido");
            rechazada(conexion, alta(2, "NULL", 1000, "NULL"), "el número es obligatorio");
        }
    }

    @Test
    void soloLasVelocidadesNormalizadas() throws SQLException {
        try (Connection conexion = conPuertos()) {
            rechazada(conexion, alta(2, 3, 50, "NULL"), "50 Mb/s no es una velocidad Ethernet");
            rechazada(conexion, alta(2, 3, "NULL", "NULL"), "la velocidad es obligatoria");
            for (int velocidad : new int[] {10, 100, 1000, 10000}) {
                aceptada(conexion, alta(2, 10 + velocidad % 7, velocidad, "NULL"), velocidad + " Mb/s es válida");
            }
        }
    }

    @Test
    void elEquipoTieneQueExistir() throws SQLException {
        try (Connection conexion = conPuertos()) {
            rechazada(conexion, alta(99, 1, 1000, "NULL"), "no existe el equipo 99");
            rechazada(conexion, alta(2, 5, 1000, "NULL").replace("(2, ", "(NULL, "), "el equipo es obligatorio");
        }
    }

    @Test
    void unNumeroSeRepiteEnEquiposDistintosPeroNoEnElMismo() throws SQLException {
        try (Connection conexion = conPuertos()) {
            rechazada(conexion, alta(2, 1, 100, "NULL"), "el switch ya tiene un puerto 1");
            aceptada(conexion, alta(1, 1, 1000, "NULL"), "el router también puede tener su puerto 1");
        }
    }

    @Test
    void laDescripcionEsOpcionalYCorta() throws SQLException {
        try (Connection conexion = conPuertos()) {
            aceptada(conexion, alta(2, 30, 100, "NULL"), "sin descripción");
            rechazada(conexion, alta(2, 31, 100, "'" + "x".repeat(101) + "'"), "una descripción de 101 caracteres");
        }
    }
}
