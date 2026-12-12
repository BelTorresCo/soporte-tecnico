package com.empresa.soporte.pregunta03.excepcion;

/**
 * Base de los errores de negocio de la Pregunta 03. El tipo permite traducirlos a una respuesta
 * HTTP (404, 409 o 400) sin que el servicio conozca la web.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Tipo { NO_ENCONTRADO, CONFLICTO, DATOS_INVALIDOS }

    private final Tipo tipo;

    public ReglaNegocioException(Tipo tipo, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
