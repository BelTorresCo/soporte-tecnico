package com.empresa.soporte.pregunta02.observadores;

import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.ObservadorSolicitud;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Suscriptor 2: registro de auditoría en memoria. En la pregunta 03 este papel lo cumplirá la
 * tabla HistorialEstado.
 */
public class AuditoriaObserver implements ObservadorSolicitud {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final List<EventoCambioEstado> eventos = new CopyOnWriteArrayList<>();

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        eventos.add(evento);
    }

    public List<EventoCambioEstado> eventos() {
        return List.copyOf(eventos);
    }

    public List<String> entradas() {
        return eventos.stream().map(AuditoriaObserver::formatear).toList();
    }

    private static String formatear(EventoCambioEstado e) {
        return String.format("%s | %s | %s -> %s | %s", FORMATO_FECHA.format(e.fecha()), e.idSolicitud(),
                e.estadoAnterior(), e.estadoNuevo(), e.detalle());
    }
}
