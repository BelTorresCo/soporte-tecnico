package com.empresa.soporte.pregunta02.atencion;

/** Lo que devuelve una transición aceptada: el estado siguiente y el detalle para el evento. */
record ResultadoTransicion(EstadoSolicitud siguiente, String detalle) {
}
