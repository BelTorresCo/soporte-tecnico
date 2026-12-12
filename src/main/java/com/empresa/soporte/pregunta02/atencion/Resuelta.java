package com.empresa.soporte.pregunta02.atencion;

import java.util.Map;

/** Estado terminal: no declara transiciones. */
final class Resuelta extends EstadoBase {

    Resuelta() {
        super(EstadoNombre.RESUELTA, Map.of());
    }
}
