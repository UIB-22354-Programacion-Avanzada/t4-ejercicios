// ProbarSQL.java
package es.uib.prgava.tema4.ejercicios;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.h2.tools.Shell;

/**
 * Ejecuta uno o varios ficheros de {@code src/main/resources/ejercicios} sobre una base de datos en
 * memoria y muestra lo que sale, como en la consola. El primer argumento dice con qué empieza la
 * base de datos: {@code biblioteca}, {@code red} o {@code vacia}. Los siguientes son los ficheros,
 * que se ejecutan en orden. Por ejemplo:
 *
 * <pre>
 * mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ejercicios.ProbarSQL -Dexec.args="biblioteca 4.2.2a.sql"
 * mvn -q compile exec:java -Dexec.mainClass=es.uib.prgava.tema4.ejercicios.ProbarSQL -Dexec.args="vacia 4.1.2-matriculas.sql 4.1.2-plano.sql"
 * </pre>
 *
 * <p>Ya está escrito: no forma parte de ningún ejercicio.
 */
public final class ProbarSQL {

    private ProbarSQL() { }

    public static void main(String[] args) throws SQLException, IOException {
        if (args.length < 2) {
            System.out.println("Uso: ProbarSQL biblioteca|red|vacia fichero.sql [otro.sql ...]");
            return;
        }
        String url = "jdbc:h2:mem:prueba";
        if (!args[0].equals("vacia")) {
            url += ";INIT=RUNSCRIPT FROM 'classpath:" + args[0] + ".sql'";
        }
        StringBuilder entrada = new StringBuilder();
        for (int i = 1; i < args.length; i++) {
            for (String sentencia : sentencias(leer(args[i]))) {
                entrada.append(sentencia).append(";\n");          // una sentencia por línea
            }
        }
        if (entrada.isEmpty()) {
            System.out.println("Los ficheros no tienen ninguna sentencia todavía.");
            return;
        }
        // Se le dan las sentencias a la consola de H2 como si se escribieran a mano, y se muestra lo
        // que contesta a partir del primer indicador sql>, sin el saludo inicial.
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Shell consola = new Shell();
        consola.setIn(new ByteArrayInputStream((entrada + "exit\n").getBytes(StandardCharsets.UTF_8)));
        consola.setOut(new PrintStream(salida, true, StandardCharsets.UTF_8));
        consola.runTool("-url", url);
        String texto = salida.toString(StandardCharsets.UTF_8);
        texto = texto.substring(Math.max(texto.indexOf("sql> "), 0));
        System.out.println(texto.replace("sql> Connection closed", "").strip());
    }

    /** Las sentencias de un texto SQL, sin comentarios y cada una en una sola línea. */
    private static List<String> sentencias(String texto) {
        List<String> sentencias = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enTexto = false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (!enTexto && c == '-' && i + 1 < texto.length() && texto.charAt(i + 1) == '-') {
                while (i < texto.length() && texto.charAt(i) != '\n') {
                    i++;
                }
                c = '\n';
            }
            if (c == '\'') {
                enTexto = !enTexto;
            }
            if (c == ';' && !enTexto) {
                anadir(sentencias, actual);
                actual.setLength(0);
            } else {
                actual.append(c == '\n' || c == '\r' ? ' ' : c);
            }
        }
        anadir(sentencias, actual);
        return sentencias;
    }

    private static void anadir(List<String> sentencias, StringBuilder sentencia) {
        String limpia = sentencia.toString().strip().replaceAll(" {2,}", " ");
        if (!limpia.isEmpty()) {
            sentencias.add(limpia);
        }
    }

    private static String leer(String fichero) throws IOException {
        try (InputStream entrada = ProbarSQL.class.getResourceAsStream("/ejercicios/" + fichero)) {
            if (entrada == null) {
                throw new IllegalArgumentException("No existe src/main/resources/ejercicios/" + fichero);
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
