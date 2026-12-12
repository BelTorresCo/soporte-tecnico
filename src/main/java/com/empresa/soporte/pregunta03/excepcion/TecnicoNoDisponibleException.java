package com.empresa.soporte.pregunta03.excepcion;

/** El técnico no puede recibir esta asignación. */
public class TecnicoNoDisponibleException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public TecnicoNoDisponibleException(String mensaje) {
        super(Tipo.CONFLICTO, mensaje);
    }
}
