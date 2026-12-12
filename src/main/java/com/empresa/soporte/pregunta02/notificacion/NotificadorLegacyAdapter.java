package com.empresa.soporte.pregunta02.notificacion;

import com.empresa.soporte.pregunta02.legado.NotificadorLegacy;
import java.util.Objects;

/**
 * Adapter de objeto: implementa el contrato propio {@link Notificador} y delega en el
 * {@link NotificadorLegacy} (rol "Adaptee"), cuyo código no se modifica. Traduce el mensaje del
 * negocio (destinatario, asunto, cuerpo) a la firma legada enviar(destino, texto).
 */
public class NotificadorLegacyAdapter implements Notificador {

    private final NotificadorLegacy legado;

    public NotificadorLegacyAdapter(NotificadorLegacy legado) {
        this.legado = Objects.requireNonNull(legado, "legado");
    }

    @Override
    public void notificar(MensajeCliente mensaje) {
        Objects.requireNonNull(mensaje, "mensaje");
        legado.enviar(mensaje.destinatario(), "[" + mensaje.asunto() + "] " + mensaje.cuerpo());
    }
}
