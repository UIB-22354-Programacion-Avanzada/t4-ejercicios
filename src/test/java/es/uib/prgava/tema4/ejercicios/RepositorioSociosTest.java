// RepositorioSociosTest.java
package es.uib.prgava.tema4.ejercicios;

import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.nueva;
import static es.uib.prgava.tema4.ejercicios.BaseDeDatos.numero;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/** Ejercicio 4.3.2: RepositorioSocios. */
class RepositorioSociosTest {

    @Test
    void buscaUnSocioPorSuCorreo() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            RepositorioSocios socios = new RepositorioSocios(conexion);
            assertEquals(Optional.of(new Socio(3, "Marta Vidal", "marta.vidal@example.org")),
                    socios.buscarPorEmail("marta.vidal@example.org"));
            assertEquals(Optional.empty(), socios.buscarPorEmail("nadie@example.org"));
        }
    }

    @Test
    void listaTodosPorOrdenAlfabetico() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            List<Socio> todos = new RepositorioSocios(conexion).todos();
            assertEquals(List.of(
                    new Socio(1, "Ana Ruiz", "ana.ruiz@example.org"),
                    new Socio(4, "Joan Pons", "joan.pons@example.org"),
                    new Socio(3, "Marta Vidal", "marta.vidal@example.org"),
                    new Socio(2, "Pau Ferrer", "pau.ferrer@example.org")), todos);
        }
    }

    @Test
    void insertarDevuelveElIdQueDaLaBaseDeDatos() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            RepositorioSocios socios = new RepositorioSocios(conexion);
            int id = socios.insertar("Laia Roca", "laia.roca@example.org");
            assertEquals(5, id, "el script crea cuatro socios, así que el siguiente es el 5");
            assertEquals(Optional.of(new Socio(5, "Laia Roca", "laia.roca@example.org")),
                    socios.buscarPorEmail("laia.roca@example.org"));
            assertEquals(6, socios.insertar("Toni Mas", "toni.mas@example.org"));
        }
    }

    @Test
    void unCorreoRepetidoEsRechazadoYNoSeGuarda() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            RepositorioSocios socios = new RepositorioSocios(conexion);
            SQLException e = assertThrows(SQLException.class,
                    () -> socios.insertar("Otra Ana", "ana.ruiz@example.org"));
            assertTrue(e.getSQLState().startsWith("23"), "la rechaza la restricción UNIQUE del correo");
            assertEquals(4, numero(conexion, "SELECT COUNT(*) FROM socios"));
        }
    }

    @Test
    void unNombreConComillaSeGuardaTalCual() throws SQLException {
        try (Connection conexion = nueva("biblioteca")) {
            RepositorioSocios socios = new RepositorioSocios(conexion);
            int id = socios.insertar("Joan d'Alòs", "joan.dalos@example.org");
            assertEquals(Optional.of(new Socio(id, "Joan d'Alòs", "joan.dalos@example.org")),
                    socios.buscarPorEmail("joan.dalos@example.org"));
        }
    }
}
