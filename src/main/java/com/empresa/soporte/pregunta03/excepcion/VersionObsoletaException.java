package com.empresa.soporte.pregunta03.excepcion;

/** La solicitud fue modificada por otro usuario. */
public class VersionObsoletaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public VersionObsoletaException(String mensaje) {
        super(Tipo.CONFLICTO, mensaje);
    }
}
