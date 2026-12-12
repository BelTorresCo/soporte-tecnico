package com.empresa.soporte.pregunta03.modelo;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Un cambio de estado de una solicitud. El primer registro (estado anterior nulo) es el alta. */
@Entity
@Table(name = "historial_estado")
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 15)
    private EstadoNombre estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 15)
    private EstadoNombre estadoNuevo;

    @Column(nullable = false, length = 500)
    private String detalle;

    @Column(name = "fecha_cambio", nullable = false)
    private LocalDateTime fechaCambio;

    protected HistorialEstado() {
    }

    public HistorialEstado(Solicitud solicitud, EstadoNombre estadoAnterior, EstadoNombre estadoNuevo,
                           String detalle, LocalDateTime fechaCambio) {
        this.solicitud = solicitud;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.detalle = detalle;
        this.fechaCambio = fechaCambio;
    }

    public Long getId() {
        return id;
    }

    public Solicitud getSolicitud() {
        return solicitud;
    }

    public EstadoNombre getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoNombre getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getDetalle() {
        return detalle;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }
}
