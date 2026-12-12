package com.empresa.soporte.pregunta02.atencion;

import java.util.Set;

/**
 * Rol "State" del patrón: cada estado concreto decide qué destinos acepta y con qué condiciones.
 * Es de paquete: fuera de él solo se ve el contexto {@link SolicitudAtencion}.
 */
interface EstadoSolicitud {

    EstadoNombre nombre();

    boolean esTerminal();

    Set<EstadoNombre> destinosPermitidos();

    /** Aplica la transición o lanza una excepción sin modificar nada. */
    ResultadoTransicion transicionar(SolicitudAtencion contexto, EstadoNombre destino, DatosTransicion datos);
}
