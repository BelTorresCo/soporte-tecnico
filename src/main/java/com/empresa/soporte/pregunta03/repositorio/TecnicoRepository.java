package com.empresa.soporte.pregunta03.repositorio;

import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {

    /** Query Method: listado ordenado por nombre. */
    List<Tecnico> findAllByOrderByNombreAsc();

    /** Query Method: técnicos activos con alguna de las especialidades dadas (los asignables). */
    List<Tecnico> findByActivoTrueAndEspecialidadInOrderByNombreAsc(Collection<Especialidad> especialidades);

    /** Query Method: cuántos técnicos activos hay. */
    long countByActivoTrue();
}
