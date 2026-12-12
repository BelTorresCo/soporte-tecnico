package com.empresa.soporte.pregunta02.atencion;

/** Falta un dato que la transición exige (técnico, motivo, diagnóstico, observación). En la API: 400. */
public class DatosTransicionInvalidosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatosTransicionInvalidosException(String mensaje) {
        super(mensaje);
    }
}
