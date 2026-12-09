// ConsultasRed.java
package es.uib.prgava.tema4.ejercicios;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Ejercicio 4.3.1. Dos consultas con parámetros sobre la base de datos de la red ({@code red.sql}).
 */
public final class ConsultasRed {

    private ConsultasRed() { }

    /**
     * Las mediciones del equipo que tiene ese nombre, de la más antigua a la más reciente. Si no hay
     * ningún equipo con ese nombre, o no tiene mediciones, una lista vacía. Una medición sin
     * respuesta llega con la latencia a {@code null}, nunca a cero.
     */
    public static List<Medicion> medicionesDe(Connection conexion, String equipo) throws SQLException {
        // TODO 4.3.1
        throw new UnsupportedOperationException("TODO 4.3.1: medicionesDe");
    }

    /**
     * La latencia media del equipo que tiene ese nombre, sin contar las mediciones sin respuesta. Si
     * el equipo no existe, o no tiene ninguna medición con respuesta, {@code OptionalDouble.empty()}.
     */
    public static OptionalDouble latenciaMedia(Connection conexion, String equipo) throws SQLException {
        // TODO 4.3.1
        throw new UnsupportedOperationException("TODO 4.3.1: latenciaMedia");
    }
}
