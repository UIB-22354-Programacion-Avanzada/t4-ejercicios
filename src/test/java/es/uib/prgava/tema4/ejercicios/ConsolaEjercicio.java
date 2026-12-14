// ConsolaEjercicio.java
package es.uib.prgava.tema4.ejercicios;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.h2.tools.Shell;

/**
 * Abre la consola de texto de H2 sobre una base de datos en memoria preparada con los ficheros de
 * un ejercicio. El primer argumento dice con qué empieza la base de datos: {@code biblioteca},
 * {@code red} o {@code vacia}. Los siguientes son ficheros de {@code src/main/resources/ejercicios},
 * que se ejecutan en orden antes de abrir la consola. Por ejemplo:
 *
 * <pre>
 * mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ejercicios.ConsolaEjercicio -Dexec.args="vacia 4.1.1-soporte.sql"
 * </pre>
 *
 * <p>Si un fichero falla, se muestra el error y la consola se abre igualmente, con lo que se haya
 * podido crear hasta ese punto. Cada vez que se abre, la base de datos empieza de cero.
 */
public final class ConsolaEjercicio {

    private ConsolaEjercicio() { }

    public static void main(String[] args) throws SQLException {
        if (args.length == 0) {
            // Con el botón de play de IntelliJ no llegan argumentos: cambia aquí el ejercicio.
            args = new String[] {"vacia", "4.1.1-soporte.sql"};
        }
        String base = args[0];
        // DB_CLOSE_DELAY=-1: la base de datos en memoria sigue viva al cerrar la conexión que la
        // prepara, y la consola, que abre otra, la encuentra tal como quedó.
        String url = "jdbc:h2:mem:ejercicio;DB_CLOSE_DELAY=-1";

        try (Connection conexion = DriverManager.getConnection(url);
             Statement sentencia = conexion.createStatement()) {
            if (!base.equals("vacia")) {
                cargar(sentencia, base + ".sql");
            }
            for (int i = 1; i < args.length; i++) {
                cargar(sentencia, "ejercicios/" + args[i]);
            }
        }

        System.out.println("Escribe SQL terminado en ';'. Para ver las tablas: SHOW TABLES;");
        System.out.println("Para ver las columnas de una: SHOW COLUMNS FROM incidencias;  Para salir: exit");
        Shell.main("-url", url);
    }

    /** Ejecuta un script del classpath y dice si ha ido bien; si falla, muestra el error y sigue. */
    private static void cargar(Statement sentencia, String recurso) {
        try {
            sentencia.execute("RUNSCRIPT FROM 'classpath:" + recurso + "'");
            System.out.println("Cargado " + recurso);
        } catch (SQLException e) {
            System.out.println("Error en " + recurso + ": " + e.getMessage());
        }
    }
}
