package com.empresa.soporte.pregunta02.servicio;

/** No existe una solicitud con el ID indicado. En la API: 404. */
public class SolicitudNoEncontradaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SolicitudNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
