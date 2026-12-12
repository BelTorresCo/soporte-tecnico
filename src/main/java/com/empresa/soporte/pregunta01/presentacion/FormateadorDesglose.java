package com.empresa.soporte.pregunta01.presentacion;

import com.empresa.soporte.pregunta01.calculo.Dinero;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import java.math.BigDecimal;

/**
 * Responsabilidad única: convertir un {@link DesgloseCosto} en texto legible. No calcula ni valida,
 * y tampoco escribe en consola: devuelve el texto para que quien lo use decida dónde mostrarlo
 * (consola, vista Thymeleaf, log...).
 *
 * <p>Los importes intermedios se muestran con todos sus decimales significativos (mínimo 2) para no
 * contradecir la regla "redondear solo el total".
 */
public class FormateadorDesglose {

    private static final String FORMATO_LINEA = "%-40s %14s%n";
    private static final String SEPARADOR = "-".repeat(55) + "%n";

    public String formatear(DesgloseCosto d) {
        SolicitudServicio s = d.solicitud();
        StringBuilder texto = new StringBuilder();
        texto.append(String.format("Servicio %s | %d equipo(s) | Prioridad %s | Cliente %s%n",
                s.tipoServicio(), s.cantidadEquipos(), s.prioridad(), s.tipoCliente()));
        texto.append(String.format(SEPARADOR));
        linea(texto, "Tarifa por equipos (" + s.cantidadEquipos() + " x " + soles(d.tarifaPorEquipo()) + ")",
                soles(d.subtotalEquipos()));
        linea(texto, "Descuento por volumen (" + porcentaje(d.porcentajeDescuentoVolumen()) + ")",
                "-" + soles(d.descuentoVolumen()));
        linea(texto, "Subtotal tras volumen", soles(d.tarifaTrasVolumen()));
        linea(texto, "Descuento corporativo (" + porcentaje(d.porcentajeDescuentoCorporativo()) + ")",
                "-" + soles(d.descuentoCorporativo()));
        linea(texto, "Tarifa con descuentos", soles(d.tarifaConDescuentos()));
        linea(texto, "Recargo por urgencia (" + s.prioridad() + ")", soles(d.recargoUrgencia()));
        texto.append(String.format(SEPARADOR));
        linea(texto, "TOTAL", soles(d.total()));
        return texto.toString();
    }

    private static void linea(StringBuilder texto, String rotulo, String importe) {
        texto.append(String.format(FORMATO_LINEA, rotulo, importe));
    }

    private static String soles(BigDecimal monto) {
        BigDecimal visible = monto.scale() <= Dinero.DECIMALES ? monto : monto.stripTrailingZeros();
        if (visible.scale() < Dinero.DECIMALES) {
            visible = visible.setScale(Dinero.DECIMALES);
        }
        return "S/ " + visible.toPlainString();
    }

    private static String porcentaje(BigDecimal fraccion) {
        return fraccion.movePointRight(2).stripTrailingZeros().toPlainString() + "%";
    }
}
