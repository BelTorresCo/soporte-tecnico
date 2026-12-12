package com.empresa.soporte.pregunta01.calculo;

import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Calcula el costo de un servicio técnico y devuelve su desglose.
 *
 * <p>Orden obligatorio: tarifa por equipos -> descuento por volumen -> descuento corporativo
 * (sobre la tarifa ya descontada, sin la urgencia) -> recargo por urgencia -> redondeo del total.
 *
 * <p>No imprime nada: la presentación es responsabilidad de otra clase. Sus dependencias se
 * reciben por constructor para poder sustituirlas en pruebas o en Spring.
 */
public class CalculadoraCostoServicio {

    private final ValidadorSolicitud validador;
    private final ReglasTarifarias reglas;

    public CalculadoraCostoServicio(ValidadorSolicitud validador, ReglasTarifarias reglas) {
        this.validador = Objects.requireNonNull(validador, "validador");
        this.reglas = Objects.requireNonNull(reglas, "reglas");
    }

    public DesgloseCosto calcular(SolicitudServicio solicitud) {
        validador.validar(solicitud);

        BigDecimal tarifaPorEquipo = reglas.tarifaPorEquipo(solicitud.tipoServicio());
        BigDecimal subtotalEquipos = tarifaPorEquipo.multiply(BigDecimal.valueOf(solicitud.cantidadEquipos()));

        BigDecimal porcentajeVolumen = reglas.porcentajeDescuentoVolumen(solicitud.cantidadEquipos());
        BigDecimal descuentoVolumen = subtotalEquipos.multiply(porcentajeVolumen);
        BigDecimal tarifaTrasVolumen = subtotalEquipos.subtract(descuentoVolumen);

        BigDecimal porcentajeCorporativo = reglas.porcentajeDescuentoCliente(solicitud.tipoCliente());
        BigDecimal descuentoCorporativo = tarifaTrasVolumen.multiply(porcentajeCorporativo);
        BigDecimal tarifaConDescuentos = tarifaTrasVolumen.subtract(descuentoCorporativo);

        BigDecimal recargoUrgencia = reglas.recargo(solicitud.prioridad());
        BigDecimal total = Dinero.redondear(tarifaConDescuentos.add(recargoUrgencia));

        return new DesgloseCosto(solicitud, tarifaPorEquipo, subtotalEquipos,
                porcentajeVolumen, descuentoVolumen, tarifaTrasVolumen,
                porcentajeCorporativo, descuentoCorporativo, tarifaConDescuentos,
                recargoUrgencia, total);
    }
}
