package com.empresa.soporte.pregunta02.atencion;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Rol "Subject" del patrón Observer. Garantiza que no haya entregas duplicadas: un mismo observador
 * se registra una sola vez y un mismo evento (mismo idEvento) se entrega una sola vez.
 */
public class PublicadorEventos {

    private final Set<ObservadorSolicitud> observadores = new CopyOnWriteArraySet<>();
    private final Set<String> eventosEntregados = ConcurrentHashMap.newKeySet();

    public void suscribir(ObservadorSolicitud observador) {
        observadores.add(Objects.requireNonNull(observador, "observador"));
    }

    public void desuscribir(ObservadorSolicitud observador) {
        observadores.remove(observador);
    }

    public void publicar(EventoCambioEstado evento) {
        Objects.requireNonNull(evento, "evento");
        if (!eventosEntregados.add(evento.idEvento())) {
            return;
        }
        for (ObservadorSolicitud observador : observadores) {
            observador.alCambiarEstado(evento);
        }
    }
}
