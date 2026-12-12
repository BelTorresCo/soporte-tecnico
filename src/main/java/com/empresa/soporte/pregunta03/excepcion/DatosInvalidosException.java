package com.empresa.soporte.pregunta03.excepcion;

/** Los datos enviados no son válidos. */
public class DatosInvalidosException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public DatosInvalidosException(String mensaje) {
        super(Tipo.DATOS_INVALIDOS, mensaje);
    }
}
