package com.empresa.soporte.pregunta02.notificacion;

import java.util.Objects;

/** Mensaje para el cliente en términos del negocio: destinatario, asunto y cuerpo. */
public record MensajeCliente(String destinatario, String asunto, String cuerpo) {

    public MensajeCliente {
        Objects.requireNonNull(destinatario, "destinatario");
        Objects.requireNonNull(asunto, "asunto");
        Objects.requireNonNull(cuerpo, "cuerpo");
    }
}
