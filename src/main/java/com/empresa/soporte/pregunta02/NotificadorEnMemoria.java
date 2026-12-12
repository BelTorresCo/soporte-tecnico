package com.empresa.soporte.pregunta02;

import com.empresa.soporte.pregunta02.notificacion.MensajeCliente;
import com.empresa.soporte.pregunta02.notificacion.Notificador;
import java.util.ArrayList;
import java.util.List;

/** Implementación alternativa del contrato Notificador: demuestra que se puede sustituir el Adapter. */
class NotificadorEnMemoria implements Notificador {

    final List<MensajeCliente> mensajes = new ArrayList<>();

    @Override
    public void notificar(MensajeCliente mensaje) {
        mensajes.add(mensaje);
    }
}
