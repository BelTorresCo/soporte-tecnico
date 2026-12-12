package com.empresa.soporte.pregunta03.excepcion;

/** La solicitud está en un estado terminal. */
public class SolicitudBloqueadaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public SolicitudBloqueadaException(String mensaje) {
        super(Tipo.CONFLICTO, mensaje);
    }
}
