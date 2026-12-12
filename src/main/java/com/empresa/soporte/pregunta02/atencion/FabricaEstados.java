package com.empresa.soporte.pregunta02.atencion;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Crea el objeto de estado a partir de su nombre guardado (solo para reconstruir una solicitud
 * persistida). No decide transiciones: eso lo hace cada estado concreto.
 */
final class FabricaEstados {

    private static final Map<EstadoNombre, Supplier<EstadoSolicitud>> FABRICAS = Map.of(
            EstadoNombre.REGISTRADA, Registrada::new,
            EstadoNombre.ASIGNADA, Asignada::new,
            EstadoNombre.EN_ATENCION, EnAtencion::new,
            EstadoNombre.EN_ESPERA, EnEspera::new,
            EstadoNombre.RESUELTA, Resuelta::new,
            EstadoNombre.CANCELADA, Cancelada::new);

    private FabricaEstados() {
    }

    static EstadoSolicitud crear(EstadoNombre nombre) {
        return FABRICAS.get(Objects.requireNonNull(nombre, "estado")).get();
    }
}
