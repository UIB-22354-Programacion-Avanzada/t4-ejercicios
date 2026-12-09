// RegistroMediciones.java
package es.uib.prgava.tema4.ejercicios;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ejercicio 4.3.3. Guarda de una vez, en un lote, una serie de mediciones de la red
 * ({@code red.sql}).
 */
public final class RegistroMediciones {

    private RegistroMediciones() { }

    /**
     * Inserta una medición por cada latencia de la lista, para el equipo con ese {@code id}: la
     * primera en el instante {@code inicio}, y cada una de las siguientes un minuto después de la
     * anterior. Una latencia {@code null} es una medición sin respuesta. Las inserta todas en un
     * solo lote y devuelve cuántas filas ha insertado. Con la lista vacía no hace nada y devuelve 0.
     */
    public static int registrar(Connection conexion, int equipoId, LocalDateTime inicio,
            List<Integer> latencias) throws SQLException {
        // TODO 4.3.3
        throw new UnsupportedOperationException("TODO 4.3.3: registrar");
    }
}
