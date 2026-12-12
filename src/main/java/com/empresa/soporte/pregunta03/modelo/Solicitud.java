package com.empresa.soporte.pregunta03.modelo;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Solicitud de servicio técnico. El costo, el estado y la versión no se reciben de la interfaz:
 * los fija el servicio (costo con la Pregunta 01, estado con la Pregunta 02, versión con JPA).
 */
@Entity
@Table(name = "solicitud", uniqueConstraints = @UniqueConstraint(name = "uk_solicitud_codigo", columnNames = "codigo"))
public class Solicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_servicio", nullable = false, length = 10)
    private TipoServicio tipoServicio;

    @Column(name = "cantidad_equipos", nullable = false)
    private int cantidadEquipos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Prioridad prioridad;

    @Column(name = "costo_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoNombre estado;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(length = 500)
    private String diagnostico;

    @Column(name = "motivo_cancelacion", length = 500)
    private String motivoCancelacion;

    @Version
    @Column(nullable = false)
    private Long version;

    protected Solicitud() {
    }

    public Solicitud(String codigoTemporal, Cliente cliente, TipoServicio tipoServicio, int cantidadEquipos,
                     Prioridad prioridad, BigDecimal costoTotal, LocalDateTime fechaRegistro) {
        this.codigo = codigoTemporal;
        this.cliente = cliente;
        this.tipoServicio = tipoServicio;
        this.cantidadEquipos = cantidadEquipos;
        this.prioridad = prioridad;
        this.costoTotal = costoTotal;
        this.fechaRegistro = fechaRegistro;
        this.estado = EstadoNombre.REGISTRADA;
    }

    /** Datos que necesita la calculadora de la Pregunta 01. */
    public SolicitudServicio aSolicitudServicio() {
        return new SolicitudServicio(tipoServicio, cantidadEquipos, prioridad, cliente.getTipo());
    }

    public boolean esTerminal() {
        return estado == EstadoNombre.RESUELTA || estado == EstadoNombre.CANCELADA;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(int cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public BigDecimal getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(BigDecimal costoTotal) {
        this.costoTotal = costoTotal;
    }

    public EstadoNombre getEstado() {
        return estado;
    }

    public void setEstado(EstadoNombre estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }

    public void setMotivoCancelacion(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
    }

    public Long getVersion() {
        return version;
    }
}
