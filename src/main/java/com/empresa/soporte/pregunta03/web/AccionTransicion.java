package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import java.util.List;
import java.util.Set;

/**
 * Botón de cambio de estado para la vista: qué destino ofrece y qué dato pide. Es solo una
 * ayuda visual: quien decide si la transición es válida es el patrón State en el servidor.
 */
public class AccionTransicion {

    public enum Campo { NINGUNO, TECNICO, MOTIVO, DIAGNOSTICO, OBSERVACION }

    private final EstadoNombre destino;
    private final String titulo;
    private final String icono;
    private final String estilo;
    private final Campo campo;
    private final String ayuda;

    private AccionTransicion(EstadoNombre destino, String titulo, String icono, String estilo, Campo campo, String ayuda) {
        this.destino = destino;
        this.titulo = titulo;
        this.icono = icono;
        this.estilo = estilo;
        this.campo = campo;
        this.ayuda = ayuda;
    }

    /** Acciones para los destinos que el servidor (State) permite desde el estado actual. */
    public static List<AccionTransicion> para(EstadoNombre actual, Set<EstadoNombre> destinos) {
        return destinos.stream().map(destino -> crear(actual, destino)).toList();
    }

    private static AccionTransicion crear(EstadoNombre actual, EstadoNombre destino) {
        return switch (destino) {
            case ASIGNADA -> new AccionTransicion(destino, "Asignar técnico", "bi-person-check", "primary",
                    Campo.TECNICO, "Solo se listan técnicos activos y compatibles con el servicio.");
            case EN_ATENCION -> actual == EstadoNombre.EN_ESPERA
                    ? new AccionTransicion(destino, "Reanudar atención", "bi-play-circle", "info",
                            Campo.OBSERVACION, "Registre qué cambió para poder continuar.")
                    : new AccionTransicion(destino, "Iniciar atención", "bi-tools", "info",
                            Campo.NINGUNO, "La atención la inicia el técnico asignado.");
            case EN_ESPERA -> new AccionTransicion(destino, "Poner en espera", "bi-hourglass-split", "warning",
                    Campo.MOTIVO, "La solicitud conserva su técnico mientras espera.");
            case RESUELTA -> new AccionTransicion(destino, "Resolver", "bi-check2-circle", "success",
                    Campo.DIAGNOSTICO, "El diagnóstico es obligatorio para cerrar la solicitud.");
            case CANCELADA -> new AccionTransicion(destino, "Cancelar solicitud", "bi-x-circle", "danger",
                    Campo.MOTIVO, "La cancelación es definitiva y exige un motivo.");
            case REGISTRADA -> new AccionTransicion(destino, "Registrar", "bi-inbox", "secondary",
                    Campo.NINGUNO, "");
        };
    }

    public EstadoNombre getDestino() {
        return destino;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getIcono() {
        return icono;
    }

    public String getEstilo() {
        return estilo;
    }

    public Campo getCampo() {
        return campo;
    }

    public String getAyuda() {
        return ayuda;
    }

    public String getId() {
        return "accion-" + destino.name().toLowerCase();
    }
}
