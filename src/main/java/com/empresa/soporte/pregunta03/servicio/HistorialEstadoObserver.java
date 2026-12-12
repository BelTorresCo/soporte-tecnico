package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.ObservadorSolicitud;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.repositorio.HistorialEstadoRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import org.springframework.stereotype.Component;

/**
 * Suscriptor del Observer (Pregunta 02) que persiste cada transición aceptada en HistorialEstado.
 * Se ejecuta dentro de la transacción del servicio: el historial y el cambio de estado se
 * confirman o se revierten juntos.
 */
@Component
public class HistorialEstadoObserver implements ObservadorSolicitud {

    private final SolicitudRepository solicitudes;
    private final HistorialEstadoRepository historial;

    public HistorialEstadoObserver(SolicitudRepository solicitudes, HistorialEstadoRepository historial) {
        this.solicitudes = solicitudes;
        this.historial = historial;
    }

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        Solicitud solicitud = solicitudes.findByCodigo(evento.idSolicitud())
                .orElseThrow(() -> new IllegalStateException("No existe la solicitud " + evento.idSolicitud()));
        historial.save(new HistorialEstado(solicitud, evento.estadoAnterior(), evento.estadoNuevo(),
                evento.detalle(), evento.fecha()));
    }
}
