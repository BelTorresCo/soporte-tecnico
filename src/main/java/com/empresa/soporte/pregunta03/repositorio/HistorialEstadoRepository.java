package com.empresa.soporte.pregunta03.repositorio;

import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    /** Query Method: historial cronológico de una solicitud. */
    List<HistorialEstado> findBySolicitudIdOrderByFechaCambioAscIdAsc(Long solicitudId);

    /** Query Method: cantidad de cambios registrados de una solicitud. */
    long countBySolicitudId(Long solicitudId);

    /** Query Method de borrado: elimina el historial de una solicitud. */
    void deleteBySolicitudId(Long solicitudId);
}
