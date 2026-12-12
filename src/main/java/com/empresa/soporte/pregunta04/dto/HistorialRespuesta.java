package com.empresa.soporte.pregunta04.dto;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import java.time.LocalDateTime;

public record HistorialRespuesta(Long id, EstadoNombre estadoAnterior, EstadoNombre estadoNuevo, String detalle,
                                 LocalDateTime fechaCambio) {

    public static HistorialRespuesta de(HistorialEstado h) {
        return new HistorialRespuesta(h.getId(), h.getEstadoAnterior(), h.getEstadoNuevo(), h.getDetalle(),
                h.getFechaCambio());
    }
}
