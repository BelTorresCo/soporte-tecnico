package com.empresa.soporte.pregunta03.excepcion;

/** El recurso solicitado no existe. */
public class RecursoNoEncontradoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String mensaje) {
        super(Tipo.NO_ENCONTRADO, mensaje);
    }
}
