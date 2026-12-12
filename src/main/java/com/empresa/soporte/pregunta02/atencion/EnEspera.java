package com.empresa.soporte.pregunta02.atencion;

import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ATENCION;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ESPERA;

import java.util.Map;

/** EN_ESPERA -> EN_ATENCION (observación de reanudación obligatoria). */
final class EnEspera extends EstadoBase {

    EnEspera() {
        super(EN_ESPERA, Map.of(EN_ATENCION, EnEspera::reanudar));
    }

    private static ResultadoTransicion reanudar(SolicitudAtencion contexto, DatosTransicion datos) {
        String observacion = obligatorio(datos.observacion(), "observación de reanudación");
        return new ResultadoTransicion(new EnAtencion(), "Reanudación: " + observacion);
    }
}
