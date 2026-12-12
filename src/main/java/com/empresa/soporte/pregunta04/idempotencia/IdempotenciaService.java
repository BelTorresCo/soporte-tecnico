package com.empresa.soporte.pregunta04.idempotencia;

import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.servicio.SolicitudService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro idempotente: la solicitud y la clave se guardan en la MISMA transacción. Si dos peticiones
 * con la misma clave llegan a la vez, la clave primaria de la tabla idempotencia hace fallar a la
 * segunda, que se revierte completa (no deja una solicitud duplicada) y luego devuelve la primera.
 */
@Service
public class IdempotenciaService {

    public static final int LONGITUD_MAXIMA = 100;

    private final RegistroIdempotenciaRepository registros;
    private final SolicitudService solicitudes;
    private final Clock reloj;

    public IdempotenciaService(RegistroIdempotenciaRepository registros, SolicitudService solicitudes, Clock reloj) {
        this.registros = registros;
        this.solicitudes = solicitudes;
        this.reloj = reloj;
    }

    /** Resultado: la solicitud y si se creó ahora (true) o es una repetición (false). */
    public record Resultado(Solicitud solicitud, boolean creada) {
    }

    @Transactional
    public Resultado registrar(String clave, SolicitudForm form) {
        validarClave(clave);
        String huella = huella(form);
        Optional<Resultado> previo = repeticion(clave, huella);
        if (previo.isPresent()) {
            return previo.get();
        }
        Solicitud solicitud = solicitudes.registrar(form);
        registros.saveAndFlush(new RegistroIdempotencia(clave, huella, solicitud.getId(), LocalDateTime.now(reloj)));
        return new Resultado(solicitud, true);
    }

    /** Busca una clave ya procesada (se usa también tras perder una carrera concurrente). */
    @Transactional(readOnly = true)
    public Optional<Resultado> repeticion(String clave, String huella) {
        return registros.findById(clave).map(registro -> {
            if (!registro.getHuella().equals(huella)) {
                throw new ClaveReutilizadaException("La Idempotency-Key '" + clave
                        + "' ya se usó con otros datos. Use una clave nueva para una solicitud distinta.");
            }
            return new Resultado(solicitudes.buscar(registro.getSolicitudId()), false);
        });
    }

    public static void validarClave(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new DatosInvalidosException("El encabezado Idempotency-Key es obligatorio.");
        }
        if (clave.length() > LONGITUD_MAXIMA) {
            throw new DatosInvalidosException("Idempotency-Key admite como máximo " + LONGITUD_MAXIMA + " caracteres.");
        }
    }

    public static String huella(SolicitudForm form) {
        String datos = form.getClienteId() + "|" + form.getTipoServicio() + "|" + form.getCantidadEquipos()
                + "|" + form.getPrioridad();
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(datos.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
