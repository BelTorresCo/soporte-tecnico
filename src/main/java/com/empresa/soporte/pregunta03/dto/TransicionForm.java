package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cambio de estado: destino, versión leída y el dato que exija la transición. */
public class TransicionForm {

    @NotNull(message = "Indique el estado destino.")
    private EstadoNombre destino;

    @NotNull(message = "Falta la versión de la solicitud.")
    private Long version;

    private Long tecnicoId;

    @Size(max = 300, message = "El motivo admite hasta 300 caracteres.")
    private String motivo;

    @Size(max = 300, message = "El diagnóstico admite hasta 300 caracteres.")
    private String diagnostico;

    @Size(max = 300, message = "La observación admite hasta 300 caracteres.")
    private String observacion;

    public TransicionForm() {
    }

    public TransicionForm(EstadoNombre destino, Long version) {
        this.destino = destino;
        this.version = version;
    }

    public EstadoNombre getDestino() {
        return destino;
    }

    public void setDestino(EstadoNombre destino) {
        this.destino = destino;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
