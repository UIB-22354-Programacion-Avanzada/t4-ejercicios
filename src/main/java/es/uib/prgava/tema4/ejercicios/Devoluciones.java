// Devoluciones.java
package es.uib.prgava.tema4.ejercicios;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Ejercicio 4.3.4. La devolución de un libro de la biblioteca ({@code biblioteca.sql}), en una
 * transacción.
 */
public final class Devoluciones {

    private Devoluciones() { }

    /**
     * Anota que el préstamo con ese {@code id} se ha devuelto en esa fecha y repone el ejemplar del
     * libro, las dos cosas o ninguna.
     *
     * @throws IllegalStateException si no hay ningún préstamo con ese {@code id}, o ya estaba
     *         devuelto; en ese caso no cambia nada
     * @throws SQLException si la base de datos rechaza alguno de los dos cambios; en ese caso
     *         tampoco cambia nada
     */
    public static void devolver(Connection conexion, int prestamoId, LocalDate fecha) throws SQLException {
        // TODO 4.3.4
        throw new UnsupportedOperationException("TODO 4.3.4: devolver");
    }
}
