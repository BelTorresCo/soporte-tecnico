package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Formulario de solicitud. No tiene costo, estado ni código: el servidor los calcula y nadie
 * puede alterarlos desde la interfaz. La versión solo viaja para detectar ediciones concurrentes.
 */
public class SolicitudForm {

    @NotNull(message = "Seleccione el cliente.")
    private Long clienteId;

    @NotNull(message = "Seleccione el tipo de servicio.")
    private TipoServicio tipoServicio;

    @NotNull(message = "Ingrese la cantidad de equipos.")
    @Min(value = 1, message = "Mínimo 1 equipo.")
    @Max(value = 10, message = "Máximo 10 equipos.")
    private Integer cantidadEquipos;

    @NotNull(message = "Seleccione la prioridad.")
    private Prioridad prioridad;

    private Long version;

    public static SolicitudForm desde(Solicitud solicitud) {
        SolicitudForm form = new SolicitudForm();
        form.setClienteId(solicitud.getCliente().getId());
        form.setTipoServicio(solicitud.getTipoServicio());
        form.setCantidadEquipos(solicitud.getCantidadEquipos());
        form.setPrioridad(solicitud.getPrioridad());
        form.setVersion(solicitud.getVersion());
        return form;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public Integer getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(Integer cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
