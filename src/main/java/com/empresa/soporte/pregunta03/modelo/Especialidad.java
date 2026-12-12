package com.empresa.soporte.pregunta03.modelo;

import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import java.util.List;

/** Especialidad de un técnico y qué tipos de servicio puede atender. */
public enum Especialidad {
    SOFTWARE("Software"),
    HARDWARE("Hardware"),
    AMBAS("Software y hardware");

    private final String etiqueta;

    Especialidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean atiende(TipoServicio tipo) {
        return this == AMBAS || name().equals(tipo.name());
    }

    /** Especialidades compatibles con un tipo de servicio (la propia y AMBAS). */
    public static List<Especialidad> compatiblesCon(TipoServicio tipo) {
        return tipo == TipoServicio.SOFTWARE ? List.of(SOFTWARE, AMBAS) : List.of(HARDWARE, AMBAS);
    }
}
