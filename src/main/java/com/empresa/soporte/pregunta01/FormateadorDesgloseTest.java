package com.empresa.soporte.pregunta01;

import static com.empresa.soporte.pregunta01.dominio.Prioridad.CRITICA;
import static com.empresa.soporte.pregunta01.dominio.Prioridad.NORMAL;
import static com.empresa.soporte.pregunta01.dominio.Prioridad.URGENTE;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.CORPORATIVO;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.REGULAR;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.HARDWARE;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.SOFTWARE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.calculo.TramoDescuento;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.presentacion.FormateadorDesglose;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Pregunta 01 - Presentación del desglose")
class FormateadorDesgloseTest {

    private final FormateadorDesglose formateador = new FormateadorDesglose();

    /** Devuelve la línea del texto que empieza con el rótulo indicado. */
    private static String linea(String texto, String rotulo) {
        return texto.lines().filter(l -> l.startsWith(rotulo)).findFirst()
                .orElseThrow(() -> new AssertionError("No existe la línea '" + rotulo + "' en:\n" + texto));
    }

    private static void assertTermina(String linea, String esperado) {
        assertTrue(linea.endsWith(esperado), () -> "La línea '" + linea + "' debería terminar en '" + esperado + "'");
    }

    @Test
    @DisplayName("E13 - muestra cada importe del desglose y el total")
    void muestraDesgloseCompleto() {
        CalculadoraCostoServicio calculadora =
                new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes());
        DesgloseCosto d = calculadora.calcular(new SolicitudServicio(HARDWARE, 7, CRITICA, CORPORATIVO));

        String texto = formateador.formatear(d);

        assertAll(
                () -> assertTermina(linea(texto, "Tarifa por equipos (7 x S/ 100.00)"), "S/ 700.00"),
                () -> assertTermina(linea(texto, "Descuento por volumen (15%)"), "-S/ 105.00"),
                () -> assertTermina(linea(texto, "Subtotal tras volumen"), "S/ 595.00"),
                () -> assertTermina(linea(texto, "Descuento corporativo (5%)"), "-S/ 29.75"),
                () -> assertTermina(linea(texto, "Tarifa con descuentos"), "S/ 565.25"),
                () -> assertTermina(linea(texto, "Recargo por urgencia (CRITICA)"), "S/ 70.00"),
                () -> assertTermina(linea(texto, "TOTAL"), "S/ 635.25"));
    }

    @Test
    @DisplayName("E14 - la presentación no redondea los importes intermedios")
    void noRedondeaIntermedios() {
        ReglasTarifarias reglasDePrueba = new ReglasTarifarias(
                Map.of(SOFTWARE, new BigDecimal("13.00"), HARDWARE, new BigDecimal("100.00")),
                Map.of(NORMAL, BigDecimal.ZERO, URGENTE, new BigDecimal("30.00"), CRITICA, new BigDecimal("70.00")),
                List.of(new TramoDescuento(1, 2, BigDecimal.ZERO),
                        new TramoDescuento(3, 5, new BigDecimal("0.10")),
                        new TramoDescuento(6, 10, new BigDecimal("0.15"))),
                Map.of(REGULAR, BigDecimal.ZERO, CORPORATIVO, new BigDecimal("0.05")));
        DesgloseCosto d = new CalculadoraCostoServicio(new ValidadorSolicitud(), reglasDePrueba)
                .calcular(new SolicitudServicio(SOFTWARE, 3, NORMAL, CORPORATIVO));

        String texto = formateador.formatear(d);

        assertAll(
                () -> assertTermina(linea(texto, "Descuento corporativo (5%)"), "-S/ 1.755"),
                () -> assertTermina(linea(texto, "Tarifa con descuentos"), "S/ 33.345"),
                () -> assertTermina(linea(texto, "TOTAL"), "S/ 33.35"));
    }
}
