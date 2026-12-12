package com.empresa.soporte.pregunta02;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.notificacion.Notificador;
import com.empresa.soporte.pregunta02.notificacion.NotificadorLegacyAdapter;
import com.empresa.soporte.pregunta02.observadores.AuditoriaObserver;
import com.empresa.soporte.pregunta02.observadores.NotificacionClienteObserver;
import com.empresa.soporte.pregunta02.servicio.ServicioSolicitudes;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Ensambla el sistema como en producción: Adapter sobre el notificador legado y los dos
 * observadores exigidos (notificación al cliente y auditoría). El reloj es fijo para que las
 * fechas de los eventos sean verificables.
 */
final class Escenario {

    static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-12T15:00:00Z"), ZoneId.of("America/Lima"));
    static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 12, 10, 0);
    static final String CLIENTE = "cliente@empresa.pe";

    final NotificadorLegacyEspia legado = new NotificadorLegacyEspia();
    final AuditoriaObserver auditoria = new AuditoriaObserver();
    final PublicadorEventos publicador = new PublicadorEventos();
    final ServicioSolicitudes servicio;

    /** Sistema con el Adapter real sobre el notificador legado. */
    Escenario() {
        this(null);
    }

    /** Sistema con otra implementación del contrato Notificador (null = Adapter sobre el legado). */
    Escenario(Notificador otroNotificador) {
        Notificador notificador = otroNotificador != null ? otroNotificador : new NotificadorLegacyAdapter(legado);
        publicador.suscribir(new NotificacionClienteObserver(notificador));
        publicador.suscribir(auditoria);
        servicio = new ServicioSolicitudes(
                new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes()),
                publicador, RELOJ);
    }
}
