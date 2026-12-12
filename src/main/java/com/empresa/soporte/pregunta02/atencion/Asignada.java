package com.empresa.soporte.pregunta02.atencion;

import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.ASIGNADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.CANCELADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ATENCION;

import java.util.Map;

/** ASIGNADA -> EN_ATENCION (debe tener técnico asignado) | CANCELADA (motivo obligatorio). */
final class Asignada extends EstadoBase {

    Asignada() {
        super(ASIGNADA, Map.of(
                EN_ATENCION, Asignada::iniciarAtencion,
                CANCELADA, EstadoBase::cancelar));
    }

    private static ResultadoTransicion iniciarAtencion(SolicitudAtencion contexto, DatosTransicion datos) {
        if (contexto.tecnico() == null) {
            throw new TransicionNoPermitidaException("La solicitud " + contexto.id()
                    + " no tiene técnico asignado; no puede iniciar la atención.");
        }
        return new ResultadoTransicion(new EnAtencion(), "Atención iniciada por " + contexto.tecnico());
    }
}
