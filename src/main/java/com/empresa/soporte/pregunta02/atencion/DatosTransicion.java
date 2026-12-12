package com.empresa.soporte.pregunta02.atencion;

/**
 * Datos que acompañan un cambio de estado. Cada estado concreto toma solo el que su regla exige
 * (técnico, motivo, diagnóstico u observación); el resto puede ir nulo.
 */
public record DatosTransicion(String tecnico, String motivo, String diagnostico, String observacion) {

    public static DatosTransicion vacios() {
        return new DatosTransicion(null, null, null, null);
    }

    public static DatosTransicion conTecnico(String tecnico) {
        return new DatosTransicion(tecnico, null, null, null);
    }

    public static DatosTransicion conMotivo(String motivo) {
        return new DatosTransicion(null, motivo, null, null);
    }

    public static DatosTransicion conDiagnostico(String diagnostico) {
        return new DatosTransicion(null, null, diagnostico, null);
    }

    public static DatosTransicion conObservacion(String observacion) {
        return new DatosTransicion(null, null, null, observacion);
    }
}
