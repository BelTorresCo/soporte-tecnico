package com.empresa.soporte.pregunta02.atencion;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Comportamiento común de los estados: rechaza la repetición, los estados terminales y los destinos
 * que el estado concreto no declaró. Cada subclase declara SUS transiciones (destino -> regla) y
 * escribe SUS condiciones; no existe un switch central.
 */
abstract class EstadoBase implements EstadoSolicitud {

    /** Una transición permitida: valida sus condiciones y devuelve el estado siguiente. */
    @FunctionalInterface
    interface Regla {
        ResultadoTransicion aplicar(SolicitudAtencion contexto, DatosTransicion datos);
    }

    private final EstadoNombre nombre;
    private final Map<EstadoNombre, Regla> reglas;

    protected EstadoBase(EstadoNombre nombre, Map<EstadoNombre, Regla> reglas) {
        this.nombre = nombre;
        this.reglas = reglas.isEmpty() ? Map.of() : Collections.unmodifiableMap(new EnumMap<>(reglas));
    }

    @Override
    public final EstadoNombre nombre() {
        return nombre;
    }

    @Override
    public final boolean esTerminal() {
        return reglas.isEmpty();
    }

    @Override
    public final Set<EstadoNombre> destinosPermitidos() {
        return reglas.isEmpty()
                ? Collections.unmodifiableSet(EnumSet.noneOf(EstadoNombre.class))
                : Collections.unmodifiableSet(EnumSet.copyOf(reglas.keySet()));
    }

    @Override
    public final ResultadoTransicion transicionar(SolicitudAtencion contexto, EstadoNombre destino,
                                                  DatosTransicion datos) {
        if (destino == null) {
            throw new DatosTransicionInvalidosException("Dato obligatorio para la transición: estado destino.");
        }
        if (destino == nombre) {
            throw new TransicionNoPermitidaException(String.format(
                    "La solicitud %s ya está en %s; no se admite repetir el estado.", contexto.id(), nombre));
        }
        if (esTerminal()) {
            throw new TransicionNoPermitidaException(String.format(
                    "La solicitud %s está en %s, un estado terminal; no admite más cambios.", contexto.id(), nombre));
        }
        Regla regla = reglas.get(destino);
        if (regla == null) {
            throw new TransicionNoPermitidaException(String.format(
                    "No se permite pasar de %s a %s. Destinos permitidos: %s.", nombre, destino, destinosPermitidos()));
        }
        return regla.aplicar(contexto, datos);
    }

    /** Condición compartida: un texto obligatorio y no vacío. */
    protected static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatosTransicionInvalidosException("Dato obligatorio para la transición: " + campo + ".");
        }
        return valor.trim();
    }

    /** Cancelación con motivo obligatorio; la comparten REGISTRADA y ASIGNADA (DRY). */
    protected static ResultadoTransicion cancelar(SolicitudAtencion contexto, DatosTransicion datos) {
        String motivo = obligatorio(datos.motivo(), "motivo de cancelación");
        contexto.registrarMotivoCancelacion(motivo);
        return new ResultadoTransicion(new Cancelada(), "Cancelada. Motivo: " + motivo);
    }
}
