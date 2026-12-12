package com.empresa.soporte.pregunta02.atencion;

/**
 * Nombre de cada estado, usado solo para identificarlo (eventos, persistencia, API).
 * No contiene reglas: las transiciones y sus condiciones viven en las clases de estado concretas.
 */
public enum EstadoNombre {
    REGISTRADA,
    ASIGNADA,
    EN_ATENCION,
    EN_ESPERA,
    RESUELTA,
    CANCELADA
}
