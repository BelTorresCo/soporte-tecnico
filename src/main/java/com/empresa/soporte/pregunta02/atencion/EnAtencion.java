package com.empresa.soporte.pregunta02.atencion;

import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ATENCION;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ESPERA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.RESUELTA;

import java.util.Map;

/** EN_ATENCION -> RESUELTA (diagnóstico obligatorio) | EN_ESPERA (motivo obligatorio). */
final class EnAtencion extends EstadoBase {

    EnAtencion() {
        super(EN_ATENCION, Map.of(
                RESUELTA, EnAtencion::resolver,
                EN_ESPERA, EnAtencion::ponerEnEspera));
    }

    private static ResultadoTransicion resolver(SolicitudAtencion contexto, DatosTransicion datos) {
        String diagnostico = obligatorio(datos.diagnostico(), "diagnóstico");
        contexto.registrarDiagnostico(diagnostico);
        return new ResultadoTransicion(new Resuelta(), "Resuelta. Diagnóstico: " + diagnostico);
    }

    /** El técnico no se toca: una solicitud en espera conserva su técnico. */
    private static ResultadoTransicion ponerEnEspera(SolicitudAtencion contexto, DatosTransicion datos) {
        String motivo = obligatorio(datos.motivo(), "motivo de espera");
        return new ResultadoTransicion(new EnEspera(), "En espera. Motivo: " + motivo);
    }
}
