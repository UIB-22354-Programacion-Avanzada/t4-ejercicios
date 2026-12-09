// Medicion.java
package es.uib.prgava.tema4.ejercicios;

import java.time.LocalDateTime;

/**
 * Una medición de latencia de un equipo de la red. La latencia es un {@code Integer}, y no un
 * {@code int}, porque una medición sin respuesta no tiene latencia: es {@code null}.
 *
 * <p>Ya está escrita: la usan los ejercicios 4.3.1 y 4.3.3.
 */
public record Medicion(String equipo, LocalDateTime instante, Integer latenciaMs) { }
