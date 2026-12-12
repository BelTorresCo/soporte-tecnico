package com.empresa.soporte.pregunta04.idempotencia;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Una clave Idempotency-Key ya procesada: guarda la huella del cuerpo y la solicitud creada. */
@Entity
@Table(name = "idempotencia")
public class RegistroIdempotencia {

    @Id
    @Column(length = 100)
    private String clave;

    @Column(nullable = false, length = 64)
    private String huella;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected RegistroIdempotencia() {
    }

    public RegistroIdempotencia(String clave, String huella, Long solicitudId, LocalDateTime fecha) {
        this.clave = clave;
        this.huella = huella;
        this.solicitudId = solicitudId;
        this.fecha = fecha;
    }

    public String getClave() {
        return clave;
    }

    public String getHuella() {
        return huella;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
