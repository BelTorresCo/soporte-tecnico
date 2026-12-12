package com.empresa.soporte.pregunta03.repositorio;

import com.empresa.soporte.pregunta03.modelo.Cliente;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /** Query Method: ¿ya existe un cliente con este documento? (alta). */
    boolean existsByDocumento(String documento);

    /** Query Method: ¿otro cliente distinto usa este documento? (edición). */
    boolean existsByDocumentoAndIdNot(String documento, Long id);

    /** Query Method: listado ordenado por nombre. */
    List<Cliente> findAllByOrderByNombreAsc();
}
