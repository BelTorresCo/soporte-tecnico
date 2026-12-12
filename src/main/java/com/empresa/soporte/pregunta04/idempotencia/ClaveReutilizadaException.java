package com.empresa.soporte.pregunta04.idempotencia;

/** La misma Idempotency-Key se envió con un cuerpo distinto. */
public class ClaveReutilizadaException extends RuntimeException {

    public ClaveReutilizadaException(String mensaje) {
        super(mensaje);
    }
}
