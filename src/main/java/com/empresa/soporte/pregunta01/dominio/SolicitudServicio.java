package com.empresa.soporte.pregunta01.dominio;

/**
 * Datos de entrada para cotizar un servicio. Es un objeto de datos inmutable; su validez la
 * comprueba {@code ValidadorSolicitud} (la validación está separada del cálculo).
 */
public record SolicitudServicio(
        TipoServicio tipoServicio,
        int cantidadEquipos,
        Prioridad prioridad,
        TipoCliente tipoCliente) {
}
