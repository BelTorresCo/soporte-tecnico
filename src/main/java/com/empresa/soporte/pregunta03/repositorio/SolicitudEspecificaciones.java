package com.empresa.soporte.pregunta03.repositorio;

import com.empresa.soporte.pregunta03.dto.FiltroSolicitudes;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/** Filtros combinables: cada criterio presente agrega una condición AND. */
public final class SolicitudEspecificaciones {

    private SolicitudEspecificaciones() {
    }

    public static Specification<Solicitud> conFiltro(FiltroSolicitudes filtro) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (filtro.getEstado() != null) {
                condiciones.add(cb.equal(root.get("estado"), filtro.getEstado()));
            }
            if (filtro.getPrioridad() != null) {
                condiciones.add(cb.equal(root.get("prioridad"), filtro.getPrioridad()));
            }
            if (filtro.getTecnicoId() != null) {
                condiciones.add(cb.equal(root.get("tecnico").get("id"), filtro.getTecnicoId()));
            }
            if (filtro.getClienteId() != null) {
                condiciones.add(cb.equal(root.get("cliente").get("id"), filtro.getClienteId()));
            }
            // Rango de días inclusive: [desde 00:00, hasta + 1 día 00:00)
            if (filtro.getDesde() != null) {
                condiciones.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("fechaRegistro"),
                        filtro.getDesde().atStartOfDay()));
            }
            if (filtro.getHasta() != null) {
                condiciones.add(cb.lessThan(root.<LocalDateTime>get("fechaRegistro"),
                        filtro.getHasta().plusDays(1).atStartOfDay()));
            }
            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }
}
