package com.empresa.soporte.pregunta01.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Política única de redondeo monetario: 2 decimales, HALF_UP. Se aplica solo al total. */
public final class Dinero {

    public static final int DECIMALES = 2;
    public static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    private Dinero() {
    }

    public static BigDecimal redondear(BigDecimal monto) {
        return monto.setScale(DECIMALES, REDONDEO);
    }
}
