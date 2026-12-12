package com.empresa.soporte.pregunta02.atencion;

/** Rol "Observer": recibe cada cambio de estado aceptado. */
public interface ObservadorSolicitud {

    void alCambiarEstado(EventoCambioEstado evento);
}
