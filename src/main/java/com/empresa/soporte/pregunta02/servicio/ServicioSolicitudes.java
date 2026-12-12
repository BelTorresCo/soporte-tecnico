package com.empresa.soporte.pregunta02.servicio;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta02.atencion.DatosTransicion;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import java.time.Clock;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servicio de aplicación: registra solicitudes (calculando su costo con la pregunta 01) y delega los
 * cambios de estado en la propia solicitud. No contiene reglas de transición ni conoce al
 * notificador: por eso cambiar la implementación de Notificador no lo modifica.
 *
 * <p>Guarda las solicitudes en memoria; en la pregunta 03 se reemplaza por un repositorio JPA.
 */
public class ServicioSolicitudes {

    private final CalculadoraCostoServicio calculadora;
    private final PublicadorEventos publicador;
    private final Clock reloj;
    private final Map<String, SolicitudAtencion> solicitudes = new ConcurrentHashMap<>();
    private final AtomicInteger secuencia = new AtomicInteger();

    public ServicioSolicitudes(CalculadoraCostoServicio calculadora, PublicadorEventos publicador, Clock reloj) {
        this.calculadora = Objects.requireNonNull(calculadora, "calculadora");
        this.publicador = Objects.requireNonNull(publicador, "publicador");
        this.reloj = Objects.requireNonNull(reloj, "reloj");
    }

    public SolicitudAtencion registrar(String cliente, SolicitudServicio servicio) {
        if (cliente == null || cliente.isBlank()) {
            throw new SolicitudInvalidaException("Dato obligatorio: cliente.");
        }
        DesgloseCosto costo = calculadora.calcular(servicio);
        String id = String.format("SOL-%04d", secuencia.incrementAndGet());
        SolicitudAtencion solicitud = SolicitudAtencion.registrar(id, cliente.trim(), costo, publicador, reloj);
        solicitudes.put(id, solicitud);
        return solicitud;
    }

    public SolicitudAtencion buscar(String id) {
        return Optional.ofNullable(id)
                .map(solicitudes::get)
                .orElseThrow(() -> new SolicitudNoEncontradaException("No existe la solicitud " + id + "."));
    }

    public SolicitudAtencion cambiarEstado(String id, EstadoNombre destino, DatosTransicion datos) {
        SolicitudAtencion solicitud = buscar(id);
        solicitud.cambiarEstado(destino, datos);
        return solicitud;
    }
}
