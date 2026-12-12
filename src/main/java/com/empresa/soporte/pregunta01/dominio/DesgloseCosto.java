package com.empresa.soporte.pregunta01.dominio;

import java.math.BigDecimal;

/**
 * Resultado del cálculo con cada importe intermedio, en el orden de las reglas:
 * tarifa por equipos -> descuento por volumen -> descuento corporativo -> recargo por urgencia.
 *
 * <p>Los importes intermedios se conservan sin redondear; solo {@code total} está redondeado
 * a 2 decimales con HALF_UP.
 */
public record DesgloseCosto(
        SolicitudServicio solicitud,
        BigDecimal tarifaPorEquipo,
        BigDecimal subtotalEquipos,
        BigDecimal porcentajeDescuentoVolumen,
        BigDecimal descuentoVolumen,
        BigDecimal tarifaTrasVolumen,
        BigDecimal porcentajeDescuentoCorporativo,
        BigDecimal descuentoCorporativo,
        BigDecimal tarifaConDescuentos,
        BigDecimal recargoUrgencia,
        BigDecimal total) {
}
