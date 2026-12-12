package com.empresa.soporte.pregunta02;

import static com.empresa.soporte.pregunta01.dominio.Prioridad.CRITICA;
import static com.empresa.soporte.pregunta01.dominio.Prioridad.URGENTE;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.CORPORATIVO;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.REGULAR;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.HARDWARE;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.SOFTWARE;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.ASIGNADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.REGISTRADA;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta02.atencion.DatosTransicion;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import com.empresa.soporte.pregunta02.servicio.SolicitudNoEncontradaException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Pregunta 02 - Servicio de solicitudes integrado con la pregunta 01")
class ServicioSolicitudesTest {

    private Escenario escenario;

    @BeforeEach
    void preparar() {
        escenario = new Escenario();
    }

    @Test
    @DisplayName("E19 - registrar calcula el costo con la calculadora de la pregunta 01")
    void registrarCalculaCosto() {
        // 7 x 100 = 700.00 | 15 % -> 595.00 | 5 % corporativo -> 565.25 | + crítica 70 = 635.25
        SolicitudAtencion s = escenario.servicio.registrar(Escenario.CLIENTE,
                new SolicitudServicio(HARDWARE, 7, CRITICA, CORPORATIVO));

        assertAll(
                () -> assertEquals("SOL-0001", s.id()),
                () -> assertEquals(REGISTRADA, s.estado()),
                () -> assertEquals(new BigDecimal("635.25"), s.costo().total()),
                () -> assertEquals(0, escenario.auditoria.eventos().size(), "Registrar no es una transición"));
    }

    @Test
    @DisplayName("E20 - datos de servicio inválidos no registran nada ni emiten eventos")
    void registroInvalido() {
        assertThrows(SolicitudInvalidaException.class, () -> escenario.servicio.registrar(Escenario.CLIENTE,
                new SolicitudServicio(SOFTWARE, 0, URGENTE, REGULAR)));

        assertThrows(SolicitudNoEncontradaException.class, () -> escenario.servicio.buscar("SOL-0001"));
        assertEquals(0, escenario.auditoria.eventos().size());
    }

    @Test
    @DisplayName("E21 - el cliente es obligatorio")
    void clienteObligatorio() {
        assertThrows(SolicitudInvalidaException.class, () -> escenario.servicio.registrar(" ",
                new SolicitudServicio(SOFTWARE, 1, URGENTE, REGULAR)));
    }

    @Test
    @DisplayName("E22 - cambia el estado por ID y genera IDs correlativos")
    void cambioPorId() {
        escenario.servicio.registrar(Escenario.CLIENTE, new SolicitudServicio(SOFTWARE, 1, URGENTE, REGULAR));
        SolicitudAtencion segunda = escenario.servicio.registrar(Escenario.CLIENTE,
                new SolicitudServicio(SOFTWARE, 1, URGENTE, REGULAR));

        escenario.servicio.cambiarEstado("SOL-0002", ASIGNADA, DatosTransicion.conTecnico("Ana Torres"));

        assertEquals("SOL-0002", segunda.id());
        assertEquals(ASIGNADA, escenario.servicio.buscar("SOL-0002").estado());
        assertEquals(REGISTRADA, escenario.servicio.buscar("SOL-0001").estado());
    }

    @Test
    @DisplayName("E23 - un ID inexistente se rechaza")
    void idInexistente() {
        assertThrows(SolicitudNoEncontradaException.class,
                () -> escenario.servicio.cambiarEstado("SOL-9999", ASIGNADA, DatosTransicion.conTecnico("Ana")));
    }
}
