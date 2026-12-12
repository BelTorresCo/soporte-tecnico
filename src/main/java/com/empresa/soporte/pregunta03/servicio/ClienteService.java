package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta03.dto.ClienteForm;
import com.empresa.soporte.pregunta03.excepcion.DocumentoDuplicadoException;
import com.empresa.soporte.pregunta03.excepcion.EliminacionRestringidaException;
import com.empresa.soporte.pregunta03.excepcion.RecursoNoEncontradoException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clientes;
    private final SolicitudRepository solicitudes;

    public ClienteService(ClienteRepository clientes, SolicitudRepository solicitudes) {
        this.clientes = clientes;
        this.solicitudes = solicitudes;
    }

    public List<Cliente> listar() {
        return clientes.findAllByOrderByNombreAsc();
    }

    public Cliente buscar(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con ID " + id + "."));
    }

    /** Cantidad de solicitudes de cada cliente (para mostrar por qué no se puede eliminar). */
    public Map<Long, Long> solicitudesPorCliente() {
        Map<Long, Long> mapa = new LinkedHashMap<>();
        for (Cliente cliente : listar()) {
            mapa.put(cliente.getId(), solicitudes.countByClienteId(cliente.getId()));
        }
        return mapa;
    }

    @Transactional
    public Cliente crear(ClienteForm form) {
        String documento = form.getDocumento().trim();
        if (clientes.existsByDocumento(documento)) {
            throw duplicado(documento);
        }
        return guardar(new Cliente(form.getNombre().trim(), documento, normalizarCorreo(form.getCorreo()), form.getTipo()));
    }

    @Transactional
    public Cliente actualizar(Long id, ClienteForm form) {
        Cliente cliente = buscar(id);
        String documento = form.getDocumento().trim();
        if (clientes.existsByDocumentoAndIdNot(documento, id)) {
            throw duplicado(documento);
        }
        cliente.setNombre(form.getNombre().trim());
        cliente.setDocumento(documento);
        cliente.setCorreo(normalizarCorreo(form.getCorreo()));
        cliente.setTipo(form.getTipo());
        return guardar(cliente);
    }

    @Transactional
    public void eliminar(Long id) {
        Cliente cliente = buscar(id);
        long vinculadas = solicitudes.countByClienteId(id);
        if (vinculadas > 0) {
            throw new EliminacionRestringidaException("No se puede eliminar a " + cliente.getNombre() + ": tiene "
                    + vinculadas + " solicitud(es) vinculada(s).");
        }
        clientes.delete(cliente);
    }

    /** La restricción UNIQUE de la base es la última defensa ante dos altas simultáneas. */
    private Cliente guardar(Cliente cliente) {
        try {
            return clientes.saveAndFlush(cliente);
        } catch (DataIntegrityViolationException e) {
            throw duplicado(cliente.getDocumento());
        }
    }

    private static DocumentoDuplicadoException duplicado(String documento) {
        return new DocumentoDuplicadoException("Ya existe un cliente con el documento " + documento + ".");
    }

    private static String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
