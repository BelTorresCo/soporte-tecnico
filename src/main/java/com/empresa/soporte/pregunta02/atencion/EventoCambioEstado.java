package com.empresa.soporte.pregunta02.atencion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Evento que se emite una sola vez por cada transición aceptada.
 *
 * @param idEvento       identificador único del evento (evita entregas duplicadas)
 * @param idSolicitud    ID de la solicitud
 * @param estadoAnterior estado antes de la transición
 * @param estadoNuevo    estado después de la transición
 * @param fecha          fecha y hora del cambio
 * @param destinatario   cliente a notificar
 * @param detalle        técnico, motivo, diagnóstico u observación de la transición
 * @param costoTotal     total calculado en la pregunta 01
 */
public record EventoCambioEstado(
        String idEvento,
        String idSolicitud,
        EstadoNombre estadoAnterior,
        EstadoNombre estadoNuevo,
        LocalDateTime fecha,
        String destinatario,
        String detalle,
        BigDecimal costoTotal) {
}
