// RepositorioSocios.java
package es.uib.prgava.tema4.ejercicios;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Ejercicio 4.3.2. Un repositorio de los socios de la biblioteca ({@code biblioteca.sql}): guarda
 * socios y los busca, y fuera de esta clase nadie escribe SQL sobre la tabla {@code socios}.
 */
public final class RepositorioSocios {

    private final Connection conexion;

    /** La conexión la abre, y la cierra, quien crea el repositorio. */
    public RepositorioSocios(Connection conexion) {
        this.conexion = Objects.requireNonNull(conexion);
    }

    /**
     * Da de alta un socio y devuelve el {@code id} que le ha dado la base de datos. Si ya hay un
     * socio con ese correo, la base de datos lo rechaza, y la {@code SQLException} llega a quien
     * llama.
     */
    public int insertar(String nombre, String email) throws SQLException {
        // TODO 4.3.2
        throw new UnsupportedOperationException("TODO 4.3.2: insertar");
    }

    /** El socio con ese correo, o vacío si no hay ninguno. */
    public Optional<Socio> buscarPorEmail(String email) throws SQLException {
        // TODO 4.3.2
        throw new UnsupportedOperationException("TODO 4.3.2: buscarPorEmail");
    }

    /** Todos los socios, por orden alfabético de nombre. */
    public List<Socio> todos() throws SQLException {
        // TODO 4.3.2
        throw new UnsupportedOperationException("TODO 4.3.2: todos");
    }
}
