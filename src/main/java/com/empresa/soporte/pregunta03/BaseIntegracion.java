package com.empresa.soporte.pregunta03;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.ClienteForm;
import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.dto.TecnicoForm;
import com.empresa.soporte.pregunta03.dto.TransicionForm;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.HistorialEstadoRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import com.empresa.soporte.pregunta03.servicio.ClienteService;
import com.empresa.soporte.pregunta03.servicio.SolicitudService;
import com.empresa.soporte.pregunta03.servicio.TecnicoService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base de las pruebas de integración: contexto Spring completo con H2 en memoria (perfil "test").
 * Antes de cada prueba se vacían las tablas, en orden de dependencias.
 */
@SpringBootTest
@ActiveProfiles("test")
abstract class BaseIntegracion {

    @Autowired
    protected ClienteRepository clienteRepo;
    @Autowired
    protected TecnicoRepository tecnicoRepo;
    @Autowired
    protected SolicitudRepository solicitudRepo;
    @Autowired
    protected HistorialEstadoRepository historialRepo;
    @Autowired
    protected ClienteService clienteService;
    @Autowired
    protected TecnicoService tecnicoService;
    @Autowired
    protected SolicitudService solicitudService;

    @BeforeEach
    void limpiarBase() {
        historialRepo.deleteAllInBatch();
        solicitudRepo.deleteAllInBatch();
        tecnicoRepo.deleteAllInBatch();
        clienteRepo.deleteAllInBatch();
    }

    protected Cliente cliente(String nombre, String documento, TipoCliente tipo) {
        ClienteForm form = new ClienteForm();
        form.setNombre(nombre);
        form.setDocumento(documento);
        form.setCorreo(documento + "@example.com");
        form.setTipo(tipo);
        return clienteService.crear(form);
    }

    protected Tecnico tecnico(String nombre, Especialidad especialidad, boolean activo) {
        TecnicoForm form = new TecnicoForm();
        form.setNombre(nombre);
        form.setEspecialidad(especialidad);
        form.setActivo(activo);
        return tecnicoService.crear(form);
    }

    protected Solicitud registrar(Cliente cliente, TipoServicio tipo, int equipos, Prioridad prioridad) {
        SolicitudForm form = new SolicitudForm();
        form.setClienteId(cliente.getId());
        form.setTipoServicio(tipo);
        form.setCantidadEquipos(equipos);
        form.setPrioridad(prioridad);
        return solicitudService.registrar(form);
    }

    /** Cambia de estado usando la versión ACTUAL de la solicitud. */
    protected Solicitud cambiar(Long id, EstadoNombre destino, Long tecnicoId, String texto) {
        Solicitud actual = solicitudRepo.findById(id).orElseThrow();
        return cambiarConVersion(id, destino, actual.getVersion(), tecnicoId, texto);
    }

    protected Solicitud cambiarConVersion(Long id, EstadoNombre destino, Long version, Long tecnicoId, String texto) {
        TransicionForm form = new TransicionForm(destino, version);
        form.setTecnicoId(tecnicoId);
        form.setMotivo(texto);
        form.setDiagnostico(texto);
        form.setObservacion(texto);
        return solicitudService.cambiarEstado(id, form);
    }
}
