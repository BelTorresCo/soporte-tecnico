package com.empresa.soporte.pregunta01.validacion;

import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsabilidad única: decidir si una solicitud es válida. No calcula ni imprime.
 * Acumula todos los errores para informarlos de una sola vez.
 */
public class ValidadorSolicitud {

    public static final int MINIMO_EQUIPOS = 1;
    public static final int MAXIMO_EQUIPOS = 10;

    public void validar(SolicitudServicio solicitud) {
        if (solicitud == null) {
            throw new SolicitudInvalidaException("Dato obligatorio: solicitud.");
        }
        List<String> errores = new ArrayList<>();
        if (solicitud.tipoServicio() == null) {
            errores.add("Dato obligatorio: tipo de servicio.");
        }
        if (solicitud.prioridad() == null) {
            errores.add("Dato obligatorio: prioridad.");
        }
        if (solicitud.tipoCliente() == null) {
            errores.add("Dato obligatorio: tipo de cliente.");
        }
        int equipos = solicitud.cantidadEquipos();
        if (equipos < MINIMO_EQUIPOS || equipos > MAXIMO_EQUIPOS) {
            errores.add(String.format("La cantidad de equipos debe estar entre %d y %d (recibido: %d).",
                    MINIMO_EQUIPOS, MAXIMO_EQUIPOS, equipos));
        }
        if (!errores.isEmpty()) {
            throw new SolicitudInvalidaException(errores);
        }
    }
}
