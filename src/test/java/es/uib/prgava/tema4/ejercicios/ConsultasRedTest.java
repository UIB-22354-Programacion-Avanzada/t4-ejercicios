// ConsultasRedTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalDouble;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.3.1: ConsultasRed. */
class ConsultasRedTest {

    private static List<Integer> latencias(List<Medicion> mediciones) {
        List<Integer> latencias = new ArrayList<>();
        for (Medicion medicion : mediciones) {
            latencias.add(medicion.latenciaMs());
        }
        return latencias;
    }

    @Test
    void lasMedicionesDeUnEquipoEnOrden() throws SQLException {
        try (Connection conexion = nueva("red")) {
            List<Medicion> mediciones = ConsultasRed.medicionesDe(conexion, "router-central");
            assertEquals(4, mediciones.size());
            assertEquals(new Medicion("router-central", LocalDateTime.of(2026, 11, 20, 10, 0), 2), mediciones.get(0));
            assertEquals(List.of(2, 3, 2, 4), latencias(mediciones));
        }
    }

    @Test
    void unaMedicionSinRespuestaLlegaComoNullYNoComoCero() throws SQLException {
        try (Connection conexion = nueva("red")) {
            List<Medicion> mediciones = ConsultasRed.medicionesDe(conexion, "ap-biblioteca");
            assertEquals(Arrays.asList(25, null, 31, null), latencias(mediciones),
                    "una latencia NULL leída con getInt llega como 0: hay que leerla con getObject");
        }
    }

    @Test
    void unEquipoSinMedicionesODesconocidoDaUnaListaVacia() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertTrue(ConsultasRed.medicionesDe(conexion, "switch-planta1").isEmpty());
            assertTrue(ConsultasRed.medicionesDe(conexion, "no-existe").isEmpty());
        }
    }

    @Test
    void elNombreVaComoParametroYNoPegadoAlSql() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertTrue(ConsultasRed.medicionesDe(conexion, "x' OR '1'='1").isEmpty(),
                    "con el nombre pegado al texto de la consulta, esto devuelve las 12 mediciones");
            assertTrue(ConsultasRed.medicionesDe(conexion, "D'Artagnan").isEmpty(),
                    "un nombre con comilla no debe romper la consulta");
        }
    }

    @Test
    void laMediaNoCuentaLasMedicionesSinRespuesta() throws SQLException {
        try (Connection conexion = nueva("red")) {
            assertEquals(2.75, ConsultasRed.latenciaMedia(conexion, "router-central").getAsDouble(), 1e-9);
            assertEquals(28.0, ConsultasRed.latenciaMedia(conexion, "ap-biblioteca").getAsDouble(), 1e-9,
                    "la media de 25 y 31; si sale 14, se han contado las perdidas como cero");
        }
    }

    @Test
    void sinMedicionesNoHayMedia() throws SQLException {
        try (Connection conexion = nueva("red")) {
            OptionalDouble media = ConsultasRed.latenciaMedia(conexion, "switch-planta1");
            assertFalse(media.isPresent(), "un equipo sin mediciones no tiene media, y menos una media de 0");
            assertFalse(ConsultasRed.latenciaMedia(conexion, "no-existe").isPresent());
        }
    }
}
