package com.empresa.soporte.pregunta02.observadores;

import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.ObservadorSolicitud;
import com.empresa.soporte.pregunta02.notificacion.MensajeCliente;
import com.empresa.soporte.pregunta02.notificacion.Notificador;
import java.util.Objects;

/**
 * Suscriptor 1: avisa al cliente de cada cambio. Depende solo del contrato {@link Notificador};
 * en producción recibe el Adapter del notificador legado.
 */
public class NotificacionClienteObserver implements ObservadorSolicitud {

    private final Notificador notificador;

    public NotificacionClienteObserver(Notificador notificador) {
        this.notificador = Objects.requireNonNull(notificador, "notificador");
    }

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        String asunto = "Solicitud " + evento.idSolicitud() + ": " + evento.estadoNuevo();
        String cuerpo = String.format("Su solicitud pasó de %s a %s. %s. Costo total: S/ %s.",
                evento.estadoAnterior(), evento.estadoNuevo(), evento.detalle(), evento.costoTotal().toPlainString());
        notificador.notificar(new MensajeCliente(evento.destinatario(), asunto, cuerpo));
    }
}
