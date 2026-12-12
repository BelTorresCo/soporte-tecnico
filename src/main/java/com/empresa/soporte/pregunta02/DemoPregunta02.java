package com.empresa.soporte.pregunta02;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.atencion.SolicitudAtencion;
import com.empresa.soporte.pregunta02.legado.NotificadorLegacy;
import com.empresa.soporte.pregunta02.notificacion.Notificador;
import com.empresa.soporte.pregunta02.notificacion.NotificadorLegacyAdapter;
import com.empresa.soporte.pregunta02.observadores.AuditoriaObserver;
import com.empresa.soporte.pregunta02.observadores.NotificacionClienteObserver;
import com.empresa.soporte.pregunta02.servicio.ServicioSolicitudes;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

/**
 * Raíz de composición y demostración por consola. Aquí, y solo aquí, se decide qué implementación
 * de Notificador se usa. En NetBeans: clic derecho -> Run File (Shift+F6).
 */
public final class DemoPregunta02 {

    private DemoPregunta02() {
    }

    public static void main(String[] args) {
        // La consola de NetBeans lee la salida como UTF-8, pero en Windows Java escribe en
        // windows-1252 y las tildes salen como "?". Se fija UTF-8 para esta demostración.
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        Notificador notificador = new NotificadorLegacyAdapter(new NotificadorLegacy());
        AuditoriaObserver auditoria = new AuditoriaObserver();
        PublicadorEventos publicador = new PublicadorEventos();
        publicador.suscribir(new NotificacionClienteObserver(notificador));
        publicador.suscribir(auditoria);

        ServicioSolicitudes servicio = new ServicioSolicitudes(
                new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes()),
                publicador, Clock.systemDefaultZone());

        SolicitudAtencion solicitud = servicio.registrar("cliente@empresa.pe",
                new SolicitudServicio(TipoServicio.HARDWARE, 7, Prioridad.CRITICA, TipoCliente.CORPORATIVO));
        System.out.println("Registrada " + solicitud.id() + " | costo S/ " + solicitud.costo().total());

        System.out.println("\n--- Notificaciones al cliente (vía Adapter -> NotificadorLegacy) ---");
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();
        solicitud.ponerEnEspera("Falta repuesto");
        solicitud.reanudar("Llegó el repuesto");
        solicitud.resolver("Fuente de poder reemplazada");

        System.out.println("\n--- Intento rechazado (estado terminal) ---");
        try {
            solicitud.cancelar("Ya no lo necesito");
        } catch (RuntimeException e) {
            System.out.println("Rechazado: " + e.getMessage());
        }

        System.out.println("\n--- Auditoría (" + auditoria.eventos().size() + " eventos) ---");
        auditoria.entradas().forEach(System.out::println);
    }
}
