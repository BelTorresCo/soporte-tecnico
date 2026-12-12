package com.empresa.soporte.pregunta03.repositorio;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long>, JpaSpecificationExecutor<Solicitud> {

    /** Query Method: solicitudes vinculadas a un cliente (eliminación restringida). */
    long countByClienteId(Long clienteId);

    /** Query Method: solicitudes vinculadas a un técnico (eliminación restringida). */
    long countByTecnicoId(Long tecnicoId);

    /** Query Method: solicitudes abiertas de un técnico con tipos de servicio que dejaría de atender. */
    long countByTecnicoIdAndEstadoInAndTipoServicioIn(Long tecnicoId, Collection<EstadoNombre> estados,
                                                      Collection<TipoServicio> tipos);

    /** Query Method: distribución por estado del dashboard. */
    long countByEstado(EstadoNombre estado);

    /** Query Method: urgentes y críticas que no están en un estado terminal. */
    long countByPrioridadInAndEstadoNotIn(Collection<Prioridad> prioridades, Collection<EstadoNombre> estados);

    /** Query Method: las cinco más recientes. */
    List<Solicitud> findTop5ByOrderByFechaRegistroDescIdDesc();

    /** Query Method: búsqueda por código único (lo usa el observador de historial). */
    Optional<Solicitud> findByCodigo(String codigo);

    /** Ingresos: suma del costo de las solicitudes en un estado (null si no hay ninguna). */
    @Query("select sum(s.costoTotal) from Solicitud s where s.estado = :estado")
    BigDecimal sumarCostoPorEstado(@Param("estado") EstadoNombre estado);

    /** Carga por técnico: filas [idTecnico, estado, cantidad]. */
    @Query("select s.tecnico.id, s.estado, count(s) from Solicitud s "
            + "where s.tecnico is not null and s.estado in :estados group by s.tecnico.id, s.estado")
    List<Object[]> contarCargaPorTecnico(@Param("estados") Collection<EstadoNombre> estados);
}
