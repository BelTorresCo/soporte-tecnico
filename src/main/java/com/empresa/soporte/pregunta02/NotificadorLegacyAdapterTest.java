package com.empresa.soporte.pregunta02;

import static com.empresa.soporte.pregunta01.dominio.Prioridad.NORMAL;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.REGULAR;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.SOFTWARE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta02.legado.NotificadorLegacy;
import com.empresa.soporte.pregunta02.notificacion.MensajeCliente;
import com.empresa.soporte.pregunta02.notificacion.NotificadorLegacyAdapter;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Pregunta 02 - Adapter del notificador legado")
class NotificadorLegacyAdapterTest {

    @Test
    @DisplayName("E13 - traduce MensajeCliente a enviar(destino, texto) del legado")
    void traduceAlContratoLegado() {
        NotificadorLegacyEspia legado = new NotificadorLegacyEspia();

        new NotificadorLegacyAdapter(legado).notificar(new MensajeCliente("ana@correo.pe", "Asunto", "Cuerpo"));

        assertEquals(1, legado.envios.size());
        assertAll(
                () -> assertEquals("ana@correo.pe", legado.envios.get(0).destino()),
                () -> assertEquals("[Asunto] Cuerpo", legado.envios.get(0).texto()));
    }

    @Test
    @DisplayName("E14 - funciona con el NotificadorLegacy original, sin modificarlo")
    void usaElLegadoOriginal() {
        PrintStream consolaOriginal = System.out;
        ByteArrayOutputStream capturado = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturado));
        try {
            new NotificadorLegacyAdapter(new NotificadorLegacy())
                    .notificar(new MensajeCliente("ana@correo.pe", "Asunto", "Cuerpo"));
        } finally {
            System.setOut(consolaOriginal);
        }
        assertEquals("ana@correo.pe: [Asunto] Cuerpo", capturado.toString().trim());
    }

    @Test
    @DisplayName("E15 - se sustituye la implementación del contrato sin modificar el servicio")
    void sustitucionDeImplementacion() {
        NotificadorEnMemoria enMemoria = new NotificadorEnMemoria();
        Escenario escenario = new Escenario(enMemoria);   // misma clase ServicioSolicitudes, otro Notificador
        SolicitudAtencion solicitud = escenario.servicio.registrar(Escenario.CLIENTE,
                new SolicitudServicio(SOFTWARE, 2, NORMAL, REGULAR));

        solicitud.asignar("Ana Torres");

        assertEquals(1, enMemoria.mensajes.size());
        assertEquals(0, escenario.legado.envios.size(), "El legado no interviene");
        assertTrue(enMemoria.mensajes.get(0).asunto().contains("ASIGNADA"), enMemoria.mensajes.get(0).asunto());
    }
}
