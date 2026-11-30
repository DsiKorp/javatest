package com.dsikorp.epam.javatest.q05.sortinghashset.exception;

/**
 * Error de dominio: la lista de valores que se quiere ordenar no es válida.
 *
 * <p>Ocurre cuando la lista está vacía o cuando alguno de sus elementos es {@code null}. Un
 * {@code HashSet} admite un {@code null}, pero un {@code TreeSet} con orden natural no: si se
 * dejara pasar, la ordenación fallaría con una {@link NullPointerException} en mitad del caso de
 * uso.</p>
 */
public class InvalidValuesException extends RuntimeException {

	/**
	 * Crea el error con su mensaje.
	 *
	 * @param message descripción del problema
	 */
	public InvalidValuesException(String message) {
		super(message);
	}
}
