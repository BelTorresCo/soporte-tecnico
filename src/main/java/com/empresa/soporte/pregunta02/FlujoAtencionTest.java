package com.empresa.soporte.pregunta02;

import static com.empresa.soporte.pregunta01.dominio.Prioridad.CRITICA;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.CORPORATIVO;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.HARDWARE;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.ASIGNADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.CANCELADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ATENCION;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.EN_ESPERA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.REGISTRADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.RESUELTA;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta02.atencion.DatosTransicion;
import com.empresa.soporte.pregunta02.atencion.DatosTransicionInvalidosException;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import com.empresa.soporte.pregunta02.atencion.TransicionNoPermitidaException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Pregunta 02 - Ciclo de vida de la solicitud (State + Observer + Adapter).
 *
 * <p>R01..R08 = las ocho pruebas exigidas. Cada rechazo se verifica con
 * {@link #assertRechazoSinEventos}: el estado no cambia, no se emite ningún evento y no se
 * envía ninguna notificación al cliente.
 */
@DisplayName("Pregunta 02 - Flujo de atención de una solicitud")
class FlujoAtencionTest {

    private Escenario escenario;
    private SolicitudAtencion solicitud;

    @BeforeEach
    void registrarSolicitud() {
        escenario = new Escenario();
        solicitud = escenario.servicio.registrar(Escenario.CLIENTE,
                new SolicitudServicio(HARDWARE, 7, CRITICA, CORPORATIVO));
    }

    private List<EventoCambioEstado> eventos() {
        return escenario.auditoria.eventos();
    }

    private void assertTransicion(EventoCambioEstado evento, EstadoNombre anterior, EstadoNombre nuevo) {
        assertAll(
                () -> assertEquals(solicitud.id(), evento.idSolicitud()),
                () -> assertEquals(anterior, evento.estadoAnterior()),
                () -> assertEquals(nuevo, evento.estadoNuevo()),
                () -> assertEquals(Escenario.AHORA, evento.fecha()));
    }

    /** Ejecuta una acción que debe rechazarse y comprueba que no dejó rastro. */
    private <T extends Throwable> T assertRechazoSinEventos(Class<T> tipo, Executable accion) {
        EstadoNombre estadoAntes = solicitud.estado();
        int eventosAntes = eventos().size();
        int enviosAntes = escenario.legado.envios.size();

        T error = assertThrows(tipo, accion);

        assertEquals(estadoAntes, solicitud.estado(), "El estado no debe cambiar tras un rechazo");
        assertEquals(eventosAntes, eventos().size(), "No debe emitirse ningún evento tras un rechazo");
        assertEquals(enviosAntes, escenario.legado.envios.size(), "No debe notificarse al cliente tras un rechazo");
        return error;
    }

    // ----------------------------------------------------------------- pruebas exigidas

    @Test
    @DisplayName("R01 - flujo completo: REGISTRADA -> ASIGNADA -> EN_ATENCION -> RESUELTA")
    void flujoCompleto() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();
        solicitud.resolver("Fuente de poder reemplazada");

        assertEquals(RESUELTA, solicitud.estado());
        assertEquals("Fuente de poder reemplazada", solicitud.diagnostico());
        assertEquals(3, eventos().size(), "Un evento por transición aceptada");
        assertTransicion(eventos().get(0), REGISTRADA, ASIGNADA);
        assertTransicion(eventos().get(1), ASIGNADA, EN_ATENCION);
        assertTransicion(eventos().get(2), EN_ATENCION, RESUELTA);
        assertEquals(3, escenario.legado.envios.size(), "Una notificación por transición aceptada");
    }

    @Test
    @DisplayName("R02 - espera y reanudación: conserva el técnico y vuelve a EN_ATENCION")
    void esperaYReanudacion() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();
        solicitud.ponerEnEspera("Falta repuesto");

        assertEquals(EN_ESPERA, solicitud.estado());
        assertEquals("Ana Torres", solicitud.tecnico(), "En espera conserva su técnico");

        solicitud.reanudar("Llegó el repuesto");
        solicitud.resolver("Disco reemplazado");

        assertEquals(RESUELTA, solicitud.estado());
        assertEquals(5, eventos().size());
        assertTransicion(eventos().get(2), EN_ATENCION, EN_ESPERA);
        assertTransicion(eventos().get(3), EN_ESPERA, EN_ATENCION);
        assertTrue(eventos().get(3).detalle().contains("Llegó el repuesto"), eventos().get(3).detalle());
    }

    @Test
    @DisplayName("R03 - cancelación válida desde REGISTRADA con motivo")
    void cancelacionValida() {
        solicitud.cancelar("El cliente desistió");

        assertEquals(CANCELADA, solicitud.estado());
        assertEquals(1, eventos().size());
        assertTransicion(eventos().get(0), REGISTRADA, CANCELADA);
        assertTrue(eventos().get(0).detalle().contains("El cliente desistió"), eventos().get(0).detalle());
    }

    @Test
    @DisplayName("R04 - resolución sin diagnóstico se rechaza sin emitir eventos")
    void resolucionSinDiagnostico() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();

        DatosTransicionInvalidosException error =
                assertRechazoSinEventos(DatosTransicionInvalidosException.class, () -> solicitud.resolver("   "));

        assertTrue(error.getMessage().contains("diagnóstico"), error.getMessage());
    }

    @Test
    @DisplayName("R05 - asignación sin técnico se rechaza sin emitir eventos")
    void asignacionSinTecnico() {
        DatosTransicionInvalidosException error =
                assertRechazoSinEventos(DatosTransicionInvalidosException.class, () -> solicitud.asignar(null));

        assertTrue(error.getMessage().contains("técnico"), error.getMessage());
    }

    @Test
    @DisplayName("R06 - salto inválido REGISTRADA -> RESUELTA se rechaza sin emitir eventos")
    void saltoInvalido() {
        TransicionNoPermitidaException error = assertRechazoSinEventos(TransicionNoPermitidaException.class,
                () -> solicitud.cambiarEstado(RESUELTA, DatosTransicion.conDiagnostico("Sin revisar")));

        assertTrue(error.getMessage().contains("REGISTRADA") && error.getMessage().contains("RESUELTA"),
                error.getMessage());
    }

    @Test
    @DisplayName("R07 - repetir el estado actual (ASIGNADA -> ASIGNADA) se rechaza sin emitir eventos")
    void repeticionDeEstado() {
        solicitud.asignar("Ana Torres");

        TransicionNoPermitidaException error =
                assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.asignar("Luis Pérez"));

        assertTrue(error.getMessage().contains("repetir"), error.getMessage());
        assertEquals("Ana Torres", solicitud.tecnico(), "El rechazo no debe cambiar el técnico");
    }

    @Test
    @DisplayName("R08 - un estado terminal (RESUELTA) no admite más cambios ni eventos")
    void estadoTerminal() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();
        solicitud.resolver("Fuente de poder reemplazada");

        TransicionNoPermitidaException error =
                assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.cancelar("Tarde"));

        assertTrue(error.getMessage().contains("terminal"), error.getMessage());
        assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.resolver("Otra vez"));
    }

    // ----------------------------------------------------------------- pruebas adicionales

    @Test
    @DisplayName("E01 - CANCELADA también es terminal: no vuelve a ASIGNADA")
    void canceladaEsTerminal() {
        solicitud.cancelar("Duplicada");

        assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.asignar("Ana Torres"));
    }

    @Test
    @DisplayName("E02 - cancelación válida desde ASIGNADA")
    void cancelacionDesdeAsignada() {
        solicitud.asignar("Ana Torres");
        solicitud.cancelar("Equipo retirado por el cliente");

        assertEquals(CANCELADA, solicitud.estado());
        assertTransicion(eventos().get(1), ASIGNADA, CANCELADA);
    }

    @Test
    @DisplayName("E03 - cancelación sin motivo se rechaza")
    void cancelacionSinMotivo() {
        solicitud.asignar("Ana Torres");

        DatosTransicionInvalidosException error =
                assertRechazoSinEventos(DatosTransicionInvalidosException.class, () -> solicitud.cancelar(""));

        assertTrue(error.getMessage().contains("motivo"), error.getMessage());
    }

    @Test
    @DisplayName("E04 - EN_ATENCION no puede cancelarse (no está en la matriz)")
    void enAtencionNoSeCancela() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();

        assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.cancelar("Cliente apurado"));
    }

    @Test
    @DisplayName("E05 - espera sin motivo se rechaza")
    void esperaSinMotivo() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();

        assertRechazoSinEventos(DatosTransicionInvalidosException.class, () -> solicitud.ponerEnEspera(null));
    }

    @Test
    @DisplayName("E06 - reanudación sin observación se rechaza")
    void reanudacionSinObservacion() {
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();
        solicitud.ponerEnEspera("Falta repuesto");

        DatosTransicionInvalidosException error =
                assertRechazoSinEventos(DatosTransicionInvalidosException.class, () -> solicitud.reanudar(" "));

        assertTrue(error.getMessage().contains("observación"), error.getMessage());
    }

    @Test
    @DisplayName("E07 - iniciar atención exige técnico asignado (solicitud reconstruida sin técnico)")
    void inicioSinTecnicoAsignado() {
        solicitud = SolicitudAtencion.reconstruir("SOL-0099", Escenario.CLIENTE, solicitud.costo(),
                ASIGNADA, null, escenario.publicador, Escenario.RELOJ);

        TransicionNoPermitidaException error =
                assertRechazoSinEventos(TransicionNoPermitidaException.class, () -> solicitud.iniciarAtencion());

        assertTrue(error.getMessage().contains("técnico"), error.getMessage());
    }

    @Test
    @DisplayName("E08 - cada estado expone sus destinos permitidos según la matriz")
    void destinosPermitidosSegunMatriz() {
        assertEquals(Set.of(ASIGNADA, CANCELADA), solicitud.destinosPermitidos());
        solicitud.asignar("Ana Torres");
        assertEquals(Set.of(EN_ATENCION, CANCELADA), solicitud.destinosPermitidos());
        solicitud.iniciarAtencion();
        assertEquals(Set.of(RESUELTA, EN_ESPERA), solicitud.destinosPermitidos());
        solicitud.ponerEnEspera("Falta repuesto");
        assertEquals(Set.of(EN_ATENCION), solicitud.destinosPermitidos());
        solicitud.reanudar("Llegó el repuesto");
        solicitud.resolver("Listo");
        assertEquals(Set.of(), solicitud.destinosPermitidos());
    }

    @Test
    @DisplayName("E09 - el evento lleva ID único, estados, fecha, detalle y costo de la pregunta 01")
    void contenidoDelEvento() {
        EventoCambioEstado primero = solicitud.asignar("Ana Torres");
        EventoCambioEstado segundo = solicitud.iniciarAtencion();

        assertAll(
                () -> assertNotNull(primero.idEvento()),
                () -> assertNotEquals(primero.idEvento(), segundo.idEvento(), "Cada evento tiene ID propio"),
                () -> assertEquals("SOL-0001", primero.idSolicitud()),
                () -> assertEquals(Escenario.AHORA, primero.fecha()),
                () -> assertTrue(primero.detalle().contains("Ana Torres"), primero.detalle()),
                () -> assertEquals(new BigDecimal("635.25"), primero.costoTotal()));
    }

    @Test
    @DisplayName("E10 - la notificación llega al cliente a través del Adapter y del notificador legado")
    void notificacionPorAdapter() {
        solicitud.asignar("Ana Torres");

        NotificadorLegacyEspia.Envio envio = escenario.legado.envios.get(0);
        assertAll(
                () -> assertEquals(Escenario.CLIENTE, envio.destino()),
                () -> assertTrue(envio.texto().startsWith("[Solicitud SOL-0001: ASIGNADA]"), envio.texto()),
                () -> assertTrue(envio.texto().contains("S/ 635.25"), envio.texto()));
    }

    @Test
    @DisplayName("E11 - la auditoría registra una línea legible por transición")
    void auditoriaLegible() {
        solicitud.asignar("Ana Torres");

        assertEquals(List.of("2026-12-12T10:00 | SOL-0001 | REGISTRADA -> ASIGNADA | Técnico asignado: Ana Torres"),
                escenario.auditoria.entradas());
    }

    @Test
    @DisplayName("E12 - el destino nulo se rechaza como dato inválido")
    void destinoNulo() {
        assertRechazoSinEventos(DatosTransicionInvalidosException.class,
                () -> solicitud.cambiarEstado(null, DatosTransicion.vacios()));
    }
}
