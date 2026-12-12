package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Criterios de búsqueda combinables; los que vienen vacíos no filtran. */
public class FiltroSolicitudes {

    private EstadoNombre estado;
    private Prioridad prioridad;
    private Long tecnicoId;
    private Long clienteId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    /** Parámetros del filtro como "&clave=valor..." para conservarlos al paginar. */
    public String getParametros() {
        StringBuilder sb = new StringBuilder();
        agregar(sb, "estado", estado);
        agregar(sb, "prioridad", prioridad);
        agregar(sb, "tecnicoId", tecnicoId);
        agregar(sb, "clienteId", clienteId);
        agregar(sb, "desde", desde);
        agregar(sb, "hasta", hasta);
        return sb.toString();
    }

    public boolean isActivo() {
        return !getParametros().isEmpty();
    }

    private static void agregar(StringBuilder sb, String clave, Object valor) {
        if (valor != null) {
            sb.append('&').append(clave).append('=').append(valor);
        }
    }

    public EstadoNombre getEstado() {
        return estado;
    }

    public void setEstado(EstadoNombre estado) {
        this.estado = estado;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }
}
