package com.empresa.soporte.pregunta02;

import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.ASIGNADA;
import static com.empresa.soporte.pregunta02.atencion.EstadoNombre.REGISTRADA;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.empresa.soporte.pregunta02.atencion.EventoCambioEstado;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.observadores.AuditoriaObserver;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Pregunta 02 - Observer sin eventos duplicados")
class PublicadorEventosTest {

    private static EventoCambioEstado evento(String idEvento) {
        return new EventoCambioEstado(idEvento, "SOL-0001", REGISTRADA, ASIGNADA, Escenario.AHORA,
                Escenario.CLIENTE, "Técnico asignado: Ana Torres", new BigDecimal("635.25"));
    }

    @Test
    @DisplayName("E16 - suscribir dos veces el mismo observador no duplica la entrega")
    void suscripcionRepetida() {
        PublicadorEventos publicador = new PublicadorEventos();
        AuditoriaObserver auditoria = new AuditoriaObserver();
        publicador.suscribir(auditoria);
        publicador.suscribir(auditoria);

        publicador.publicar(evento("SOL-0001-1"));

        assertEquals(1, auditoria.eventos().size());
    }

    @Test
    @DisplayName("E17 - publicar dos veces el mismo evento lo entrega una sola vez")
    void eventoRepetido() {
        PublicadorEventos publicador = new PublicadorEventos();
        AuditoriaObserver auditoria = new AuditoriaObserver();
        publicador.suscribir(auditoria);

        publicador.publicar(evento("SOL-0001-1"));
        publicador.publicar(evento("SOL-0001-1"));
        publicador.publicar(evento("SOL-0001-2"));

        assertEquals(2, auditoria.eventos().size());
    }

    @Test
    @DisplayName("E18 - un observador dado de baja deja de recibir eventos")
    void desuscripcion() {
        PublicadorEventos publicador = new PublicadorEventos();
        AuditoriaObserver auditoria = new AuditoriaObserver();
        publicador.suscribir(auditoria);
        publicador.desuscribir(auditoria);

        publicador.publicar(evento("SOL-0001-1"));

        assertEquals(0, auditoria.eventos().size());
    }
}
