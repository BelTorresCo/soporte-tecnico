package com.empresa.soporte.pregunta02.atencion;

import java.util.Map;

/** Estado terminal: no declara transiciones. */
final class Cancelada extends EstadoBase {

    Cancelada() {
        super(EstadoNombre.CANCELADA, Map.of());
    }
}
