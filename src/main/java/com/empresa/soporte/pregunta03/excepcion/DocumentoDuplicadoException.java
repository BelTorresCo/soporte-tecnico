package com.empresa.soporte.pregunta03.excepcion;

/** Ya existe un cliente con ese documento. */
public class DocumentoDuplicadoException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public DocumentoDuplicadoException(String mensaje) {
        super(Tipo.CONFLICTO, mensaje);
    }
}
