package com.empresa.soporte.pregunta03.config;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import com.empresa.soporte.pregunta02.atencion.PublicadorEventos;
import com.empresa.soporte.pregunta02.legado.NotificadorLegacy;
import com.empresa.soporte.pregunta02.notificacion.Notificador;
import com.empresa.soporte.pregunta02.notificacion.NotificadorLegacyAdapter;
import com.empresa.soporte.pregunta02.observadores.NotificacionClienteObserver;
import com.empresa.soporte.pregunta03.servicio.HistorialEstadoObserver;
import com.empresa.soporte.pregunta03.servicio.ObservadorTrasConfirmar;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Integra las preguntas 01 y 02 en Spring sin modificarlas: la calculadora, el notificador
 * (Adapter) y el publicador de eventos (Observer) se registran como beans.
 */
@Configuration
public class ConfiguracionDominio {

    @Bean
    public Clock reloj(@Value("${app.zona-horaria:America/Lima}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }

    @Bean
    public CalculadoraCostoServicio calculadoraCostoServicio() {
        return new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes());
    }

    @Bean
    public Notificador notificador() {
        return new NotificadorLegacyAdapter(new NotificadorLegacy());
    }

    /**
     * Suscriptores: el historial se guarda DENTRO de la transacción del cambio de estado (si algo
     * falla, se revierte junto con la solicitud); la notificación al cliente se envía DESPUÉS del
     * commit, para no avisar de un cambio que terminó revirtiéndose.
     */
    @Bean
    public PublicadorEventos publicadorEventos(HistorialEstadoObserver historial, Notificador notificador) {
        PublicadorEventos publicador = new PublicadorEventos();
        publicador.suscribir(historial);
        publicador.suscribir(new ObservadorTrasConfirmar(new NotificacionClienteObserver(notificador)));
        return publicador;
    }
}
