package com.empresa.soporte.pregunta01.dominio;

import java.util.List;

/** Se lanza cuando los datos de una solicitud no cumplen las validaciones. Reúne todos los errores. */
public class SolicitudInvalidaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient List<String> errores;

    public SolicitudInvalidaException(String error) {
        this(List.of(error));
    }

    public SolicitudInvalidaException(List<String> errores) {
        super(String.join(" ", errores));
        this.errores = List.copyOf(errores);
    }

    public List<String> getErrores() {
        return errores;
    }
}
