package com.empresa.soporte.pregunta02.atencion;

import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.ASIGNADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.CANCELADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.REGISTRADA;

import java.util.Map;

/** REGISTRADA -> ASIGNADA (técnico obligatorio) | CANCELADA (motivo obligatorio). */
final class Registrada extends EstadoBase {

    Registrada() {
        super(REGISTRADA, Map.of(
                ASIGNADA, Registrada::asignar,
                CANCELADA, EstadoBase::cancelar));
    }

    private static ResultadoTransicion asignar(SolicitudAtencion contexto, DatosTransicion datos) {
        String tecnico = obligatorio(datos.tecnico(), "técnico");
        contexto.registrarTecnico(tecnico);
        return new ResultadoTransicion(new Asignada(), "Técnico asignado: " + tecnico);
    }
}
