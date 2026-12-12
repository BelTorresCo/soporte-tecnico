package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.ObservadorSolicitud;
import java.util.Objects;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Decorador de un observador: si hay una transacción en curso, entrega el evento solo cuando
 * esta se confirma (afterCommit). Si la transacción se revierte, el evento no se entrega.
 */
public class ObservadorTrasConfirmar implements ObservadorSolicitud {

    private final ObservadorSolicitud delegado;

    public ObservadorTrasConfirmar(ObservadorSolicitud delegado) {
        this.delegado = Objects.requireNonNull(delegado, "delegado");
    }

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            delegado.alCambiarEstado(evento);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                delegado.alCambiarEstado(evento);
            }
        });
    }
}
