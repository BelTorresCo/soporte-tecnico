package com.empresa.soporte.pregunta04.dto;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Representación JSON de una solicitud (no expone la entidad JPA). */
public record SolicitudRespuesta(Long id, String codigo, Long clienteId, String cliente, Long tecnicoId,
                                 String tecnico, TipoServicio tipoServicio, int cantidadEquipos,
                                 Prioridad prioridad, BigDecimal costoTotal, EstadoNombre estado,
                                 LocalDateTime fechaRegistro, String diagnostico, String motivoCancelacion,
                                 Long version) {

    public static SolicitudRespuesta de(Solicitud s) {
        return new SolicitudRespuesta(s.getId(), s.getCodigo(), s.getCliente().getId(), s.getCliente().getNombre(),
                s.getTecnico() != null ? s.getTecnico().getId() : null,
                s.getTecnico() != null ? s.getTecnico().getNombre() : null,
                s.getTipoServicio(), s.getCantidadEquipos(), s.getPrioridad(), s.getCostoTotal(), s.getEstado(),
                s.getFechaRegistro(), s.getDiagnostico(), s.getMotivoCancelacion(), s.getVersion());
    }
}
