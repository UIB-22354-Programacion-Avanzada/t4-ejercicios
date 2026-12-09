// TransaccionesSqlTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.ejecutarComoConsola;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.filas;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.numero;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.sinCarga;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.url;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.2.4: una devolución en una transacción, en ejercicios/4.2.4-devolver.sql y 4.2.4-deshacer.sql. */
class TransaccionesSqlTest {

    @Test
    void laDevolucionQuedaAnotadaYElEjemplarRepuesto() throws SQLException {
        String url = url("biblioteca");
        try (Connection conexion = DriverManager.getConnection(url)) {
            ejecutarComoConsola(conexion, "4.2.4-devolver.sql");
            // Se mira desde OTRA conexión: solo ve los cambios si la transacción se ha confirmado.
            try (Connection otra = DriverManager.getConnection(sinCarga(url))) {
                assertEquals(List.of(List.of("2026-11-25")),
                        filas(otra, "SELECT fecha_devolucion FROM prestamos WHERE id = 5"),
                        "el préstamo de Marta debe quedar devuelto, y visible para otras conexiones (¿falta el COMMIT?)");
                assertEquals(1, numero(otra, "SELECT disponibles FROM libros WHERE titulo = 'Eva Luna'"),
                        "a Eva Luna le debe quedar un ejemplar disponible (¿falta el COMMIT?)");
                assertEquals(7, numero(otra, "SELECT COUNT(*) FROM prestamos"), "devolver no crea préstamos nuevos");
                assertEquals(3, numero(otra, "SELECT COUNT(*) FROM prestamos WHERE fecha_devolucion IS NULL"),
                        "quedan tres préstamos sin devolver: solo cambia el de Marta");
            }
        }
    }

    @Test
    void elIntentoFallidoLoDejaTodoComoEstaba() throws SQLException {
        String url = url("biblioteca");
        try (Connection conexion = DriverManager.getConnection(url)) {
            ejecutarComoConsola(conexion, "4.2.4-deshacer.sql");
            try (Connection otra = DriverManager.getConnection(sinCarga(url))) {
                for (Connection quien : List.of(conexion, otra)) {
                    assertEquals(List.of(List.of("2026-09-20")),
                            filas(quien, "SELECT fecha_devolucion FROM prestamos WHERE id = 4"),
                            "la fecha de devolución de Paula no debe cambiar: si cambia, la primera sentencia se "
                                    + "confirmó sola (¿falta SET AUTOCOMMIT OFF, o el ROLLBACK?)");
                    assertEquals(2, numero(quien, "SELECT disponibles FROM libros WHERE titulo = 'Paula'"));
                }
            }
        }
    }
}
