package com.empresa.soporte.pregunta03;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.TransicionNoPermitidaException;
import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.excepcion.SolicitudBloqueadaException;
import com.empresa.soporte.pregunta03.excepcion.TecnicoNoDisponibleException;
import com.empresa.soporte.pregunta03.excepcion.VersionObsoletaException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@DisplayName("Pregunta 03 - Reglas de solicitudes, transacciones y concurrencia")
class SolicitudServiceTest extends BaseIntegracion {

    private Cliente corporativo;
    private Tecnico software;
    private Tecnico hardware;
    private Tecnico ambasInactivo;

    @BeforeEach
    void datos() {
        corporativo = cliente("Comercial Andina S.A.C.", "20512345671", TipoCliente.CORPORATIVO);
        software = tecnico("Luis Pérez", Especialidad.SOFTWARE, true);
        hardware = tecnico("Carla Ramos", Especialidad.HARDWARE, true);
        ambasInactivo = tecnico("Miguel Salas", Especialidad.AMBAS, false);
    }

    private List<HistorialEstado> historial(Long id) {
        return historialRepo.findBySolicitudIdOrderByFechaCambioAscIdAsc(id);
    }

    @Test
    @DisplayName("Registrar calcula el costo con la Pregunta 01 y crea el primer historial")
    void registrarCalculaCostoEHistorial() {
        // 7 x 100 = 700 | 15 % -> 595 | 5 % corporativo -> 565.25 | + crítica 70 = 635.25
        Solicitud s = registrar(corporativo, TipoServicio.HARDWARE, 7, Prioridad.CRITICA);

        assertEquals(0, new BigDecimal("635.25").compareTo(s.getCostoTotal()));
        assertEquals(EstadoNombre.REGISTRADA, s.getEstado());
        assertEquals(String.format("SOL-%05d", s.getId()), s.getCodigo());
        List<HistorialEstado> h = historial(s.getId());
        assertEquals(1, h.size());
        assertNull(h.get(0).getEstadoAnterior());
        assertEquals(EstadoNombre.REGISTRADA, h.get(0).getEstadoNuevo());
    }

    @Test
    @DisplayName("El servidor rechaza cantidades fuera de 1 a 10 aunque la interfaz no las valide")
    void cantidadInvalidaSeRechaza() {
        assertThrows(SolicitudInvalidaException.class,
                () -> registrar(corporativo, TipoServicio.SOFTWARE, 0, Prioridad.NORMAL));
        assertThrows(SolicitudInvalidaException.class,
                () -> registrar(corporativo, TipoServicio.SOFTWARE, 11, Prioridad.NORMAL));
        assertEquals(0, solicitudRepo.count());
    }

    @Test
    @DisplayName("Asignación incompatible: un técnico de software no recibe un servicio de hardware")
    void asignacionIncompatibleSeRechaza() {
        Solicitud s = registrar(corporativo, TipoServicio.HARDWARE, 2, Prioridad.NORMAL);

        assertThrows(TecnicoNoDisponibleException.class,
                () -> cambiar(s.getId(), EstadoNombre.ASIGNADA, software.getId(), null));

        Solicitud actual = solicitudRepo.findById(s.getId()).orElseThrow();
        assertEquals(EstadoNombre.REGISTRADA, actual.getEstado());
        assertNull(actual.getTecnico());
        assertEquals(1, historial(s.getId()).size());
    }

    @Test
    @DisplayName("Asignación a un técnico inactivo se rechaza")
    void asignacionInactivoSeRechaza() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 2, Prioridad.NORMAL);

        assertThrows(TecnicoNoDisponibleException.class,
                () -> cambiar(s.getId(), EstadoNombre.ASIGNADA, ambasInactivo.getId(), null));
        assertEquals(EstadoNombre.REGISTRADA, solicitudRepo.findById(s.getId()).orElseThrow().getEstado());
    }

    @Test
    @DisplayName("Flujo completo: cada cambio queda en el historial y en espera se conserva el técnico")
    void flujoCompletoConHistorial() {
        Solicitud s = registrar(corporativo, TipoServicio.HARDWARE, 3, Prioridad.URGENTE);
        cambiar(s.getId(), EstadoNombre.ASIGNADA, hardware.getId(), null);
        cambiar(s.getId(), EstadoNombre.EN_ATENCION, null, null);
        cambiar(s.getId(), EstadoNombre.EN_ESPERA, null, "Falta repuesto");

        Solicitud enEspera = solicitudRepo.findById(s.getId()).orElseThrow();
        assertEquals(EstadoNombre.EN_ESPERA, enEspera.getEstado());
        assertNotNull(enEspera.getTecnico(), "En espera conserva su técnico");
        assertEquals(1, solicitudRepo.countByTecnicoId(hardware.getId()), "Sigue vinculada al mismo técnico");

        cambiar(s.getId(), EstadoNombre.EN_ATENCION, null, "Llegó el repuesto");
        Solicitud resuelta = cambiar(s.getId(), EstadoNombre.RESUELTA, null, "Se cambió la fuente");

        assertEquals(EstadoNombre.RESUELTA, resuelta.getEstado());
        assertEquals("Se cambió la fuente", resuelta.getDiagnostico());
        List<HistorialEstado> h = historial(s.getId());
        assertEquals(6, h.size());
        for (int i = 1; i < h.size(); i++) {
            assertEquals(h.get(i - 1).getEstadoNuevo(), h.get(i).getEstadoAnterior(), "Historial encadenado");
        }
    }

    @Test
    @DisplayName("Una transición fuera de la matriz se rechaza sin tocar el historial")
    void transicionNoPermitida() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);

        assertThrows(TransicionNoPermitidaException.class,
                () -> cambiar(s.getId(), EstadoNombre.RESUELTA, null, "Sin revisar"));
        assertEquals(1, historial(s.getId()).size());
    }

    @Test
    @DisplayName("Versión obsoleta: el segundo cambio basado en la versión antigua se rechaza")
    void versionObsoletaSeRechaza() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);
        Long versionLeida = s.getVersion();

        cambiarConVersion(s.getId(), EstadoNombre.ASIGNADA, versionLeida, software.getId(), null);

        assertThrows(VersionObsoletaException.class,
                () -> cambiarConVersion(s.getId(), EstadoNombre.CANCELADA, versionLeida, null, "Duplicada"));
        Solicitud actual = solicitudRepo.findById(s.getId()).orElseThrow();
        assertEquals(EstadoNombre.ASIGNADA, actual.getEstado());
        assertEquals(2, historial(s.getId()).size());
    }

    @Test
    @DisplayName("Versión JPA: guardar una copia desactualizada lanza un error de bloqueo optimista")
    void versionJpaDetectaCopiaDesactualizada() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);
        Solicitud copiaVieja = solicitudRepo.findById(s.getId()).orElseThrow();

        cambiar(s.getId(), EstadoNombre.ASIGNADA, software.getId(), null);
        copiaVieja.setPrioridad(Prioridad.CRITICA);

        assertThrows(ObjectOptimisticLockingFailureException.class, () -> solicitudRepo.saveAndFlush(copiaVieja));
    }

    @Test
    @DisplayName("Rollback: si falla la persistencia del historial, el cambio de estado también se revierte")
    void errorDePersistenciaRevierteTodo() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);
        String motivoDemasiadoLargo = "x".repeat(600);   // el detalle del historial admite 500

        assertThrows(DataAccessException.class,
                () -> cambiar(s.getId(), EstadoNombre.CANCELADA, null, motivoDemasiadoLargo));

        Solicitud actual = solicitudRepo.findById(s.getId()).orElseThrow();
        assertEquals(EstadoNombre.REGISTRADA, actual.getEstado(), "El estado no cambió");
        assertNull(actual.getMotivoCancelacion());
        assertEquals(1, historial(s.getId()).size(), "No quedó historial del cambio fallido");
        assertEquals(s.getVersion(), actual.getVersion(), "La versión no avanzó");
    }

    @Test
    @DisplayName("Una solicitud resuelta no se puede editar ni eliminar")
    void terminalNoSeEditaNiElimina() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);
        cambiar(s.getId(), EstadoNombre.ASIGNADA, software.getId(), null);
        cambiar(s.getId(), EstadoNombre.EN_ATENCION, null, null);
        Solicitud resuelta = cambiar(s.getId(), EstadoNombre.RESUELTA, null, "Listo");

        SolicitudForm form = SolicitudForm.desde(resuelta);
        form.setCantidadEquipos(5);
        assertThrows(SolicitudBloqueadaException.class, () -> solicitudService.actualizar(s.getId(), form));
        assertThrows(SolicitudBloqueadaException.class,
                () -> solicitudService.eliminar(s.getId(), resuelta.getVersion()));
        assertTrue(solicitudRepo.existsById(s.getId()));
    }

    @Test
    @DisplayName("Editar recalcula el costo; el costo no se recibe del formulario")
    void editarRecalculaCosto() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);   // 60 x 0.95 = 57.00
        SolicitudForm form = SolicitudForm.desde(s);
        form.setCantidadEquipos(6);                                                           // 360 -> 306 -> 290.70
        form.setPrioridad(Prioridad.URGENTE);                                                 // + 30 = 320.70

        Solicitud editada = solicitudService.actualizar(s.getId(), form);

        assertEquals(0, new BigDecimal("320.70").compareTo(editada.getCostoTotal()));
    }

    @Test
    @DisplayName("Eliminar una solicitud abierta borra también su historial")
    void eliminarSolicitudAbierta() {
        Solicitud s = registrar(corporativo, TipoServicio.SOFTWARE, 1, Prioridad.NORMAL);

        solicitudService.eliminar(s.getId(), s.getVersion());

        assertEquals(0, solicitudRepo.count());
        assertEquals(0, historialRepo.count());
    }
}
