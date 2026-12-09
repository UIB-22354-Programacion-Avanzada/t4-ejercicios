// SoporteTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.aceptada;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.ejecutar;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.filas;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.rechazada;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.tieneColumna;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.tieneTabla;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.1.1: las tablas del servicio de soporte, en ejercicios/4.1.1-soporte.sql. */
class SoporteTest {

    private static final String FICHERO = "4.1.1-soporte.sql";

    /** Una base de datos con las tablas del ejercicio y unos datos mínimos: dos técnicos, dos equipos, una incidencia. */
    private static Connection conDatos() throws SQLException {
        Connection conexion = nueva(null);
        ejecutar(conexion, FICHERO);
        aceptada(conexion, "INSERT INTO tecnicos (nombre, extension) VALUES ('Lluís Serra', '4501')", "un técnico");
        aceptada(conexion, "INSERT INTO tecnicos (nombre, extension) VALUES ('Marta Pons', '4502')", "otro técnico");
        aceptada(conexion, "INSERT INTO equipos (nombre, ubicacion) VALUES ('servidor-web', 'CPD')", "un equipo");
        aceptada(conexion, "INSERT INTO equipos (nombre, ubicacion) VALUES ('ap-biblioteca', 'Biblioteca')", "otro equipo");
        aceptada(conexion, "INSERT INTO incidencias (equipo_id, apertura, descripcion) "
                + "VALUES (1, DATE '2026-11-03', 'No responde')", "una incidencia abierta, sin fecha de cierre");
        return conexion;
    }

    @Test
    void creaLasCuatroTablas() throws SQLException {
        try (Connection conexion = nueva(null)) {
            ejecutar(conexion, FICHERO);
            for (String tabla : List.of("tecnicos", "equipos", "incidencias", "asignaciones")) {
                assertTrue(tieneTabla(conexion, tabla), "falta la tabla " + tabla);
            }
        }
    }

    @Test
    void cadaDatoEstaEnSuTabla() throws SQLException {
        try (Connection conexion = nueva(null)) {
            ejecutar(conexion, FICHERO);
            assertTrue(tieneColumna(conexion, "tecnicos", "extension"), "la extensión es un dato del técnico");
            assertTrue(tieneColumna(conexion, "equipos", "ubicacion"), "la ubicación es un dato del equipo");
            assertTrue(tieneColumna(conexion, "incidencias", "apertura"), "la apertura es un dato de la incidencia");
            assertTrue(tieneColumna(conexion, "incidencias", "cierre"), "el cierre es un dato de la incidencia");
            assertTrue(tieneColumna(conexion, "asignaciones", "horas"),
                    "las horas no son del técnico ni de la incidencia, sino de la pareja: van en asignaciones");
            assertFalse(tieneColumna(conexion, "tecnicos", "horas"), "las horas no son un dato del técnico");
            assertFalse(tieneColumna(conexion, "incidencias", "horas"), "las horas no son un dato de la incidencia");
        }
    }

    @Test
    void lasClavesAjenasVanDondeTocan() throws SQLException {
        try (Connection conexion = nueva(null)) {
            ejecutar(conexion, FICHERO);
            assertTrue(tieneColumna(conexion, "incidencias", "equipo_id"),
                    "la relación 1:N entre equipos e incidencias es una clave ajena en el lado N");
            assertFalse(tieneColumna(conexion, "equipos", "incidencia_id"),
                    "la clave ajena de una relación 1:N nunca va en el lado 1");
            assertTrue(tieneColumna(conexion, "asignaciones", "tecnico_id"), "falta asignaciones.tecnico_id");
            assertTrue(tieneColumna(conexion, "asignaciones", "incidencia_id"), "falta asignaciones.incidencia_id");
            assertFalse(tieneColumna(conexion, "incidencias", "tecnico_id"),
                    "con una columna tecnico_id en incidencias, cada incidencia solo podría tener un técnico");
        }
    }

    @Test
    void unaIncidenciaPuedeTenerVariosTecnicosYUnTecnicoVariasIncidencias() throws SQLException {
        try (Connection conexion = conDatos()) {
            aceptada(conexion, "INSERT INTO incidencias (equipo_id, apertura, descripcion) "
                    + "VALUES (2, DATE '2026-11-04', 'Se cae cada hora')", "una segunda incidencia");
            aceptada(conexion, "INSERT INTO asignaciones (tecnico_id, incidencia_id, horas) VALUES (1, 1, 2.5)", "Lluís en la 1");
            aceptada(conexion, "INSERT INTO asignaciones (tecnico_id, incidencia_id, horas) VALUES (2, 1, 1.0)", "Marta en la 1");
            aceptada(conexion, "INSERT INTO asignaciones (tecnico_id, incidencia_id, horas) VALUES (1, 2, 3.0)", "Lluís en la 2");
            List<List<String>> enLaPrimera = filas(conexion, """
                    SELECT t.nombre FROM asignaciones a JOIN tecnicos t ON t.id = a.tecnico_id
                    WHERE a.incidencia_id = 1 ORDER BY t.nombre
                    """);
            assertEquals(List.of(List.of("Lluís Serra"), List.of("Marta Pons")), enLaPrimera);
        }
    }

    @Test
    void lasClavesAjenasSeComprueban() throws SQLException {
        try (Connection conexion = conDatos()) {
            rechazada(conexion, "INSERT INTO incidencias (equipo_id, apertura, descripcion) "
                    + "VALUES (99, DATE '2026-11-03', 'x')", "no existe el equipo 99");
            rechazada(conexion, "INSERT INTO asignaciones (tecnico_id, incidencia_id, horas) VALUES (99, 1, 1)",
                    "no existe el técnico 99");
            rechazada(conexion, "INSERT INTO asignaciones (tecnico_id, incidencia_id, horas) VALUES (1, 99, 1)",
                    "no existe la incidencia 99");
        }
    }

    @Test
    void losDatosObligatoriosNoPuedenFaltar() throws SQLException {
        try (Connection conexion = conDatos()) {
            rechazada(conexion, "INSERT INTO incidencias (equipo_id, descripcion) VALUES (1, 'x')",
                    "una incidencia sin fecha de apertura");
            rechazada(conexion, "INSERT INTO equipos (nombre, ubicacion) VALUES ('servidor-web', 'Otro sitio')",
                    "dos equipos con el mismo nombre");
            rechazada(conexion, "INSERT INTO tecnicos (nombre) VALUES ('Sin extensión')", "un técnico sin extensión");
        }
    }
}
