// ConsolaSQL.java
package es.uib.prgava.tema4;

import java.sql.SQLException;

import org.h2.tools.Shell;

/**
 * Abre la consola de texto de H2 sobre una base de datos en memoria cargada con uno de los scripts
 * del tema: {@code biblioteca} (por omisión) o {@code red}. Cada vez que se abre, empieza desde
 * los datos del script, así que se puede probar cualquier cosa sin miedo a estropear nada.
 */
public final class ConsolaSQL {

    private ConsolaSQL() { }

    public static void main(String[] args) throws SQLException {
        String script = args.length > 0 ? args[0] : "biblioteca";
        String url = "jdbc:h2:mem:" + script + ";INIT=RUNSCRIPT FROM 'classpath:" + script + ".sql'";
        Shell.main("-url", url);
    }
}
