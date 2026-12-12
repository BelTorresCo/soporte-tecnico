package com.empresa.soporte.pregunta01.calculo;

import java.math.BigDecimal;
import java.util.Objects;

/** Rango cerrado de cantidad de equipos [desde, hasta] con su porcentaje de descuento (0.10 = 10 %). */
public record TramoDescuento(int desde, int hasta, BigDecimal porcentaje) {

    public TramoDescuento {
        Objects.requireNonNull(porcentaje, "porcentaje");
        if (desde < 1 || hasta < desde) {
            throw new IllegalArgumentException("Tramo inválido: " + desde + "-" + hasta);
        }
        if (porcentaje.signum() < 0 || porcentaje.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("Porcentaje fuera de rango: " + porcentaje);
        }
    }

    public boolean incluye(int cantidad) {
        return cantidad >= desde && cantidad <= hasta;
    }
}
