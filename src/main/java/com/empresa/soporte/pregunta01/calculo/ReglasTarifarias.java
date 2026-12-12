package com.empresa.soporte.pregunta01.calculo;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Único lugar donde viven los parámetros del negocio (tarifas, recargos, tramos y descuentos).
 * Elimina los números mágicos del código legado: cambiar una tarifa o agregar un tramo no exige
 * tocar la calculadora (abierto a extensión, cerrado a modificación).
 */
public record ReglasTarifarias(
        Map<TipoServicio, BigDecimal> tarifasPorEquipo,
        Map<Prioridad, BigDecimal> recargosPorPrioridad,
        List<TramoDescuento> tramosVolumen,
        Map<TipoCliente, BigDecimal> descuentosPorCliente) {

    public ReglasTarifarias {
        tarifasPorEquipo = copiaCompleta(tarifasPorEquipo, TipoServicio.class, "tarifa");
        recargosPorPrioridad = copiaCompleta(recargosPorPrioridad, Prioridad.class, "recargo");
        descuentosPorCliente = copiaCompleta(descuentosPorCliente, TipoCliente.class, "descuento de cliente");
        tramosVolumen = List.copyOf(Objects.requireNonNull(tramosVolumen, "tramosVolumen"));
        if (tramosVolumen.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos un tramo de descuento por volumen.");
        }
    }

    /** Reglas corporativas vigentes según el enunciado. */
    public static ReglasTarifarias vigentes() {
        return new ReglasTarifarias(
                Map.of(TipoServicio.SOFTWARE, new BigDecimal("60.00"),
                        TipoServicio.HARDWARE, new BigDecimal("100.00")),
                Map.of(Prioridad.NORMAL, new BigDecimal("0.00"),
                        Prioridad.URGENTE, new BigDecimal("30.00"),
                        Prioridad.CRITICA, new BigDecimal("70.00")),
                List.of(new TramoDescuento(1, 2, new BigDecimal("0.00")),
                        new TramoDescuento(3, 5, new BigDecimal("0.10")),
                        new TramoDescuento(6, 10, new BigDecimal("0.15"))),
                Map.of(TipoCliente.REGULAR, new BigDecimal("0.00"),
                        TipoCliente.CORPORATIVO, new BigDecimal("0.05")));
    }

    public BigDecimal tarifaPorEquipo(TipoServicio tipo) {
        return tarifasPorEquipo.get(tipo);
    }

    public BigDecimal recargo(Prioridad prioridad) {
        return recargosPorPrioridad.get(prioridad);
    }

    public BigDecimal porcentajeDescuentoCliente(TipoCliente tipoCliente) {
        return descuentosPorCliente.get(tipoCliente);
    }

    public BigDecimal porcentajeDescuentoVolumen(int cantidadEquipos) {
        return tramosVolumen.stream()
                .filter(tramo -> tramo.incluye(cantidadEquipos))
                .map(TramoDescuento::porcentaje)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No hay tramo de descuento para " + cantidadEquipos + " equipos."));
    }

    /** Copia defensiva que además exige un valor para cada constante del enum (falla al configurar, no al cobrar). */
    private static <K extends Enum<K>> Map<K, BigDecimal> copiaCompleta(
            Map<K, BigDecimal> origen, Class<K> claves, String concepto) {
        Objects.requireNonNull(origen, concepto);
        EnumMap<K, BigDecimal> copia = new EnumMap<>(claves);
        copia.putAll(origen);
        for (K clave : claves.getEnumConstants()) {
            if (copia.get(clave) == null) {
                throw new IllegalArgumentException("Falta " + concepto + " para " + clave + ".");
            }
        }
        return Collections.unmodifiableMap(copia);
    }
}
