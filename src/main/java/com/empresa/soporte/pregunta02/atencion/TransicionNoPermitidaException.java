package com.empresa.soporte.pregunta02.atencion;

/** La transición no está en la matriz: salto inválido, repetición o estado terminal. En la API: 409. */
public class TransicionNoPermitidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TransicionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
