package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta02.atencion.DatosTransicion;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import com.empresa.soporte.pregunta03.dto.FiltroSolicitudes;
import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.dto.TransicionForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.excepcion.RecursoNoEncontradoException;
import com.empresa.soporte.pregunta03.excepcion.SolicitudBloqueadaException;
import com.empresa.soporte.pregunta03.excepcion.TecnicoNoDisponibleException;
import com.empresa.soporte.pregunta03.excepcion.VersionObsoletaException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.HistorialEstadoRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudEspecificaciones;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Casos de uso de solicitudes. Reúne las tres preguntas: el costo lo calcula la Pregunta 01,
 * las transiciones las decide el patrón State de la Pregunta 02 y el historial lo guarda un
 * observador, todo dentro de una sola transacción.
 */
@Service
@Transactional(readOnly = true)
public class SolicitudService {

    public static final int TAMANIO_PAGINA = 10;

    private final SolicitudRepository solicitudes;
    private final ClienteRepository clientes;
    private final TecnicoRepository tecnicos;
    private final HistorialEstadoRepository historial;
    private final CalculadoraCostoServicio calculadora;
    private final PublicadorEventos publicador;
    private final Clock reloj;

    public SolicitudService(SolicitudRepository solicitudes, ClienteRepository clientes, TecnicoRepository tecnicos,
                            HistorialEstadoRepository historial, CalculadoraCostoServicio calculadora,
                            PublicadorEventos publicador, Clock reloj) {
        this.solicitudes = solicitudes;
        this.clientes = clientes;
        this.tecnicos = tecnicos;
        this.historial = historial;
        this.calculadora = calculadora;
        this.publicador = publicador;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------------ consultas

    /** Filtros combinables, 10 por página, de la más reciente a la más antigua. */
    public Page<Solicitud> buscar(FiltroSolicitudes filtro, int pagina) {
        if (filtro.getDesde() != null && filtro.getHasta() != null && filtro.getDesde().isAfter(filtro.getHasta())) {
            throw new DatosInvalidosException("La fecha inicial no puede ser posterior a la fecha final.");
        }
        Pageable orden = PageRequest.of(Math.max(pagina, 0), TAMANIO_PAGINA,
                Sort.by(Sort.Order.desc("fechaRegistro"), Sort.Order.desc("id")));
        return solicitudes.findAll(SolicitudEspecificaciones.conFiltro(filtro), orden);
    }

    public Solicitud buscar(Long id) {
        return solicitudes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la solicitud con ID " + id + "."));
    }

    public List<HistorialEstado> historial(Long id) {
        return historial.findBySolicitudIdOrderByFechaCambioAscIdAsc(id);
    }

    /** Desglose del costo con las reglas de la Pregunta 01. */
    public DesgloseCosto desglose(Solicitud solicitud) {
        return calculadora.calcular(solicitud.aSolicitudServicio());
    }

    /** Destinos que el estado actual acepta, según la Pregunta 02. */
    public Set<EstadoNombre> destinosPermitidos(Solicitud solicitud) {
        return atencion(solicitud).destinosPermitidos();
    }

    // ------------------------------------------------------------------ registro y edición

    @Transactional
    public Solicitud registrar(SolicitudForm form) {
        Cliente cliente = cliente(form.getClienteId());
        DesgloseCosto costo = calculadora.calcular(datosServicio(form, cliente));
        LocalDateTime ahora = LocalDateTime.now(reloj);

        Solicitud solicitud = solicitudes.save(new Solicitud("TMP-" + UUID.randomUUID(), cliente,
                form.getTipoServicio(), form.getCantidadEquipos(), form.getPrioridad(), costo.total(), ahora));
        solicitud.setCodigo(String.format("SOL-%05d", solicitud.getId()));
        historial.save(new HistorialEstado(solicitud, null, EstadoNombre.REGISTRADA,
                "Solicitud registrada. Costo calculado: S/ " + costo.total().toPlainString(), ahora));
        return solicitudes.saveAndFlush(solicitud);
    }

    @Transactional
    public Solicitud actualizar(Long id, SolicitudForm form) {
        Solicitud solicitud = buscar(id);
        verificarNoTerminal(solicitud, "editar");
        verificarVersion(solicitud, form.getVersion());
        Cliente cliente = cliente(form.getClienteId());
        DesgloseCosto costo = calculadora.calcular(datosServicio(form, cliente));
        Tecnico tecnico = solicitud.getTecnico();
        if (tecnico != null && !tecnico.getEspecialidad().atiende(form.getTipoServicio())) {
            throw new TecnicoNoDisponibleException("El técnico asignado (" + tecnico.getNombre()
                    + ") no atiende servicios de " + form.getTipoServicio() + ".");
        }
        solicitud.setCliente(cliente);
        solicitud.setTipoServicio(form.getTipoServicio());
        solicitud.setCantidadEquipos(form.getCantidadEquipos());
        solicitud.setPrioridad(form.getPrioridad());
        solicitud.setCostoTotal(costo.total());
        return solicitudes.saveAndFlush(solicitud);
    }

    @Transactional
    public void eliminar(Long id, Long version) {
        Solicitud solicitud = buscar(id);
        verificarNoTerminal(solicitud, "eliminar");
        verificarVersion(solicitud, version);
        historial.deleteBySolicitudId(id);
        solicitudes.delete(solicitud);
    }

    // ------------------------------------------------------------------ cambio de estado

    /**
     * Cambia el estado y registra el historial en la MISMA transacción: si falla la persistencia
     * de cualquiera de los dos, se revierten ambos. La versión recibida debe ser la actual.
     */
    @Transactional
    public Solicitud cambiarEstado(Long id, TransicionForm transicion) {
        Solicitud solicitud = buscar(id);
        verificarVersion(solicitud, transicion.getVersion());
        SolicitudAtencion atencion = atencion(solicitud);

        Tecnico tecnicoNuevo = null;
        boolean asignacionPermitida = transicion.getDestino() == EstadoNombre.ASIGNADA
                && atencion.destinosPermitidos().contains(EstadoNombre.ASIGNADA);
        if (asignacionPermitida && transicion.getTecnicoId() != null) {
            tecnicoNuevo = tecnicoAsignable(transicion.getTecnicoId(), solicitud);
        }
        DatosTransicion datos = new DatosTransicion(tecnicoNuevo != null ? tecnicoNuevo.getNombre() : null,
                transicion.getMotivo(), transicion.getDiagnostico(), transicion.getObservacion());

        EventoCambioEstado evento = atencion.cambiarEstado(transicion.getDestino(), datos);

        solicitud.setEstado(evento.estadoNuevo());
        if (tecnicoNuevo != null) {
            solicitud.setTecnico(tecnicoNuevo);
        }
        if (evento.estadoNuevo() == EstadoNombre.RESUELTA) {
            solicitud.setDiagnostico(atencion.diagnostico());
        }
        if (evento.estadoNuevo() == EstadoNombre.CANCELADA) {
            solicitud.setMotivoCancelacion(atencion.motivoCancelacion());
        }
        return solicitudes.saveAndFlush(solicitud);
    }

    // ------------------------------------------------------------------ apoyo

    private SolicitudAtencion atencion(Solicitud solicitud) {
        String tecnico = solicitud.getTecnico() != null ? solicitud.getTecnico().getNombre() : null;
        return SolicitudAtencion.reconstruir(solicitud.getCodigo(), solicitud.getCliente().getCorreo(),
                desglose(solicitud), solicitud.getEstado(), tecnico, publicador, reloj);
    }

    private Tecnico tecnicoAsignable(Long tecnicoId, Solicitud solicitud) {
        Tecnico tecnico = tecnicos.findById(tecnicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el técnico con ID " + tecnicoId + "."));
        if (!tecnico.isActivo()) {
            throw new TecnicoNoDisponibleException(tecnico.getNombre() + " está inactivo y no puede recibir asignaciones.");
        }
        if (!tecnico.getEspecialidad().atiende(solicitud.getTipoServicio())) {
            throw new TecnicoNoDisponibleException(tecnico.getNombre() + " (especialidad "
                    + tecnico.getEspecialidad().getEtiqueta() + ") no es compatible con un servicio de "
                    + solicitud.getTipoServicio() + ".");
        }
        return tecnico;
    }

    private Cliente cliente(Long clienteId) {
        if (clienteId == null) {
            throw new SolicitudInvalidaException("Dato obligatorio: cliente.");
        }
        return clientes.findById(clienteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el cliente con ID " + clienteId + "."));
    }

    private static SolicitudServicio datosServicio(SolicitudForm form, Cliente cliente) {
        int equipos = form.getCantidadEquipos() != null ? form.getCantidadEquipos() : 0;
        return new SolicitudServicio(form.getTipoServicio(), equipos, form.getPrioridad(), cliente.getTipo());
    }

    private static void verificarNoTerminal(Solicitud solicitud, String accion) {
        if (solicitud.esTerminal()) {
            throw new SolicitudBloqueadaException("La solicitud " + solicitud.getCodigo() + " está "
                    + solicitud.getEstado() + "; no se puede " + accion + ".");
        }
    }

    private static void verificarVersion(Solicitud solicitud, Long versionRecibida) {
        if (versionRecibida == null) {
            throw new DatosInvalidosException("Dato obligatorio: versión de la solicitud.");
        }
        if (!versionRecibida.equals(solicitud.getVersion())) {
            throw new VersionObsoletaException("La solicitud " + solicitud.getCodigo()
                    + " fue modificada por otro usuario (versión enviada " + versionRecibida + ", versión actual "
                    + solicitud.getVersion() + "). Recargue la página e intente de nuevo.");
        }
    }
}
