package com.empresa.soporte.pregunta01;

import static com.empresa.soporte.pregunta01.dominio.Prioridad.CRITICA;
import static com.empresa.soporte.pregunta01.dominio.Prioridad.NORMAL;
import static com.empresa.soporte.pregunta01.dominio.Prioridad.URGENTE;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.CORPORATIVO;
import static com.empresa.soporte.pregunta01.dominio.TipoCliente.REGULAR;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.HARDWARE;
import static com.empresa.soporte.pregunta01.dominio.TipoServicio.SOFTWARE;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.calculo.TramoDescuento;
import com.empresa.soporte.pregunta01.dominio.DesgloseCosto;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * Pruebas de la Pregunta 01.
 *
 * <p>Los valores esperados NO se obtienen llamando al código de producción: se calcularon a mano
 * siguiendo el orden oficial (tarifa por equipos -> descuento por volumen -> descuento corporativo
 * -> recargo por urgencia -> redondeo HALF_UP del total) y se escriben como literales. El cálculo
 * paso a paso queda en el comentario de cada prueba.
 *
 * <p>Pruebas R01..R10 = las diez exigidas por el enunciado. Pruebas E.. = adicionales.
 */
@DisplayName("Pregunta 01 - Cálculo del costo de un servicio técnico")
class CalculadoraCostoServicioTest {

    private CalculadoraCostoServicio calculadora;

    @BeforeEach
    void crearCalculadora() {
        calculadora = new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes());
    }

    private DesgloseCosto calcular(TipoServicio tipo, int equipos, Prioridad prioridad, TipoCliente cliente) {
        return calculadora.calcular(new SolicitudServicio(tipo, equipos, prioridad, cliente));
    }

    /** Compara importes por valor (ignora la escala); se usa para los importes intermedios. */
    private static void assertMonto(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real),
                () -> "Se esperaba " + esperado + " pero se obtuvo " + real);
    }

    @Nested
    @DisplayName("Límites del descuento por volumen")
    class LimitesDeVolumen {

        @Test
        @DisplayName("R01 - 1 equipo (límite inferior): 0 % de descuento")
        void unEquipoNoTieneDescuento() {
            // 1 x 100 = 100.00 | volumen 0 % = 0.00 | regular | + urgente 30 = 130.00
            DesgloseCosto d = calcular(HARDWARE, 1, URGENTE, REGULAR);

            assertMonto("0", d.porcentajeDescuentoVolumen());
            assertEquals(new BigDecimal("130.00"), d.total());
        }

        @Test
        @DisplayName("E01 - 2 equipos (último sin descuento): 0 %")
        void dosEquiposNoTienenDescuento() {
            // 2 x 60 = 120.00 | volumen 0 % | regular | + crítica 70 = 190.00
            DesgloseCosto d = calcular(SOFTWARE, 2, CRITICA, REGULAR);

            assertMonto("0", d.porcentajeDescuentoVolumen());
            assertEquals(new BigDecimal("190.00"), d.total());
        }

        @Test
        @DisplayName("R02 - 3 equipos (inicia tramo): 10 % de descuento")
        void tresEquiposTienenDiezPorCiento() {
            // 3 x 60 = 180.00 | 10 % = 18.00 -> 162.00 | regular | + urgente 30 = 192.00
            DesgloseCosto d = calcular(SOFTWARE, 3, URGENTE, REGULAR);

            assertMonto("0.10", d.porcentajeDescuentoVolumen());
            assertMonto("18.00", d.descuentoVolumen());
            assertEquals(new BigDecimal("192.00"), d.total());
        }

        @Test
        @DisplayName("R03 - 5 equipos (cierra tramo): 10 % de descuento")
        void cincoEquiposTienenDiezPorCiento() {
            // 5 x 100 = 500.00 | 10 % = 50.00 -> 450.00 | regular | + normal 0 = 450.00
            DesgloseCosto d = calcular(HARDWARE, 5, NORMAL, REGULAR);

            assertMonto("0.10", d.porcentajeDescuentoVolumen());
            assertEquals(new BigDecimal("450.00"), d.total());
        }

        @Test
        @DisplayName("R04 - 6 equipos (inicia tramo): 15 % de descuento")
        void seisEquiposTienenQuincePorCiento() {
            // 6 x 60 = 360.00 | 15 % = 54.00 -> 306.00 | regular | + normal 0 = 306.00
            DesgloseCosto d = calcular(SOFTWARE, 6, NORMAL, REGULAR);

            assertMonto("0.15", d.porcentajeDescuentoVolumen());
            assertMonto("54.00", d.descuentoVolumen());
            assertEquals(new BigDecimal("306.00"), d.total());
        }

        @Test
        @DisplayName("R05 - 10 equipos (límite superior): 15 % de descuento")
        void diezEquiposTienenQuincePorCiento() {
            // 10 x 100 = 1000.00 | 15 % = 150.00 -> 850.00 | regular | + urgente 30 = 880.00
            DesgloseCosto d = calcular(HARDWARE, 10, URGENTE, REGULAR);

            assertMonto("0.15", d.porcentajeDescuentoVolumen());
            assertEquals(new BigDecimal("880.00"), d.total());
        }
    }

    @Nested
    @DisplayName("Rechazo de datos inválidos")
    class Rechazos {

        @Test
        @DisplayName("R06 - 0 equipos se rechaza")
        void ceroEquiposSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calcular(SOFTWARE, 0, NORMAL, REGULAR));

            assertTrue(ex.getMessage().contains("entre 1 y 10"), ex.getMessage());
        }

        @Test
        @DisplayName("R07 - 11 equipos se rechaza")
        void onceEquiposSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calcular(HARDWARE, 11, NORMAL, REGULAR));

            assertTrue(ex.getMessage().contains("entre 1 y 10"), ex.getMessage());
        }

        @Test
        @DisplayName("R08 - tipo de servicio inválido (\"REDES\") se rechaza")
        void tipoInvalidoSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calculadora.calcular(new SolicitudServicio(
                            TipoServicio.desdeTexto("REDES"), 2, NORMAL, REGULAR)));

            assertTrue(ex.getMessage().contains("REDES"), ex.getMessage());
        }

        @Test
        @DisplayName("R09 - prioridad nula se rechaza")
        void prioridadNulaSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calcular(SOFTWARE, 2, null, REGULAR));

            assertTrue(ex.getMessage().contains("prioridad"), ex.getMessage());
        }

        @Test
        @DisplayName("E02 - tipo de servicio nulo se rechaza")
        void tipoNuloSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calcular(null, 2, NORMAL, REGULAR));

            assertTrue(ex.getMessage().contains("tipo de servicio"), ex.getMessage());
        }

        @Test
        @DisplayName("E03 - prioridad inexistente (\"ALTA\") se rechaza")
        void prioridadInexistenteSeRechaza() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> Prioridad.desdeTexto("ALTA"));

            assertTrue(ex.getMessage().contains("ALTA"), ex.getMessage());
        }

        @Test
        @DisplayName("E04 - se informan todos los errores a la vez")
        void acumulaTodosLosErrores() {
            SolicitudInvalidaException ex = assertThrows(SolicitudInvalidaException.class,
                    () -> calculadora.calcular(new SolicitudServicio(null, -5, null, null)));

            assertEquals(4, ex.getErrores().size(), ex.getErrores().toString());
        }

        @Test
        @DisplayName("E05 - solicitud nula se rechaza")
        void solicitudNulaSeRechaza() {
            assertThrows(SolicitudInvalidaException.class, () -> calculadora.calcular(null));
        }
    }

    @Nested
    @DisplayName("Reglas combinadas")
    class ReglasCombinadas {

        @Test
        @DisplayName("R10 - cliente corporativo con prioridad CRÍTICA: desglose completo")
        void corporativoCritico() {
            // 7 x 100            = 700.00
            // volumen 15 %       = 105.00 -> 595.00
            // corporativo 5 %    =  29.75 -> 565.25   (sobre la tarifa ya descontada)
            // recargo crítica    =  70.00 -> 635.25   (la urgencia NO recibe descuento)
            DesgloseCosto d = calcular(HARDWARE, 7, CRITICA, CORPORATIVO);

            assertAll(
                    () -> assertMonto("100", d.tarifaPorEquipo()),
                    () -> assertMonto("700.00", d.subtotalEquipos()),
                    () -> assertMonto("105.00", d.descuentoVolumen()),
                    () -> assertMonto("29.75", d.descuentoCorporativo()),
                    () -> assertMonto("565.25", d.tarifaConDescuentos()),
                    () -> assertMonto("70.00", d.recargoUrgencia()),
                    () -> assertEquals(new BigDecimal("635.25"), d.total()));
        }

        @Test
        @DisplayName("E06 - el 5 % corporativo se aplica sobre la tarifa ya descontada")
        void corporativoSobreTarifaDescontada() {
            // 3 x 100 = 300.00 | 10 % = 30.00 -> 270.00 | 5 % = 13.50 -> 256.50 | + urgente 30 = 286.50
            // (el código legado devolvía 282.15 e imprimía 297.0)
            DesgloseCosto d = calcular(HARDWARE, 3, URGENTE, CORPORATIVO);

            assertMonto("13.50", d.descuentoCorporativo());
            assertEquals(new BigDecimal("286.50"), d.total());
        }

        @Test
        @DisplayName("E07 - cliente regular no recibe descuento corporativo")
        void regularSinDescuentoCorporativo() {
            // 7 x 60 = 420.00 | 15 % = 63.00 -> 357.00 | regular 0 | + normal 0 = 357.00
            DesgloseCosto d = calcular(SOFTWARE, 7, NORMAL, REGULAR);

            assertMonto("0", d.descuentoCorporativo());
            assertEquals(new BigDecimal("357.00"), d.total());
        }
    }

    @Nested
    @DisplayName("Redondeo y responsabilidades")
    class RedondeoYResponsabilidades {

        @Test
        @DisplayName("E08 - solo el total se redondea, a 2 decimales y HALF_UP")
        void soloElTotalSeRedondeaHalfUp() {
            // Reglas de prueba con tarifa S/ 13.00 (las oficiales nunca generan más de 2 decimales):
            // 3 x 13 = 39.00 | 10 % = 3.90 -> 35.10 | 5 % = 1.755 -> 33.345 | + normal 0 = 33.345
            // HALF_UP -> 33.35.  Con HALF_EVEN saldría 33.34 y redondeando cada paso también 33.34.
            ReglasTarifarias reglasDePrueba = new ReglasTarifarias(
                    Map.of(SOFTWARE, new BigDecimal("13.00"), HARDWARE, new BigDecimal("100.00")),
                    Map.of(NORMAL, BigDecimal.ZERO, URGENTE, new BigDecimal("30.00"),
                            CRITICA, new BigDecimal("70.00")),
                    List.of(new TramoDescuento(1, 2, BigDecimal.ZERO),
                            new TramoDescuento(3, 5, new BigDecimal("0.10")),
                            new TramoDescuento(6, 10, new BigDecimal("0.15"))),
                    Map.of(REGULAR, BigDecimal.ZERO, CORPORATIVO, new BigDecimal("0.05")));
            CalculadoraCostoServicio calc = new CalculadoraCostoServicio(new ValidadorSolicitud(), reglasDePrueba);

            DesgloseCosto d = calc.calcular(new SolicitudServicio(SOFTWARE, 3, NORMAL, CORPORATIVO));

            assertMonto("1.755", d.descuentoCorporativo());   // intermedio sin redondear
            assertMonto("33.345", d.tarifaConDescuentos());   // intermedio sin redondear
            assertEquals(new BigDecimal("33.35"), d.total());
        }

        @Test
        @DisplayName("E09 - el cálculo no escribe en consola (presentación separada)")
        void calcularNoEscribeEnConsola() {
            PrintStream consolaOriginal = System.out;
            ByteArrayOutputStream capturado = new ByteArrayOutputStream();
            System.setOut(new PrintStream(capturado));
            try {
                calcular(HARDWARE, 7, CRITICA, CORPORATIVO);
            } finally {
                System.setOut(consolaOriginal);
            }
            assertEquals("", capturado.toString());
        }
    }

    @Nested
    @DisplayName("Conversión desde texto (formularios / API)")
    class ConversionDesdeTexto {

        @Test
        @DisplayName("E10 - acepta minúsculas, espacios y tilde")
        void aceptaTextoNormalizado() {
            assertAll(
                    () -> assertEquals(SOFTWARE, TipoServicio.desdeTexto(" software ")),
                    () -> assertEquals(CRITICA, Prioridad.desdeTexto("Crítica")),
                    () -> assertEquals(URGENTE, Prioridad.desdeTexto("urgente")));
        }

        @Test
        @DisplayName("E11 - texto nulo o vacío se rechaza como obligatorio")
        void textoVacioSeRechaza() {
            assertAll(
                    () -> assertThrows(SolicitudInvalidaException.class, () -> TipoServicio.desdeTexto(null)),
                    () -> assertThrows(SolicitudInvalidaException.class, () -> Prioridad.desdeTexto("  ")));
        }
    }

    /**
     * E12 - Tabla completa (2 tipos x 10 cantidades x 3 prioridades x 2 clientes = 120 casos)
     * generada por un oráculo independiente en Python (herramientas/oraculo_pregunta01.py),
     * que no comparte código con la implementación Java.
     */
    @ParameterizedTest(name = "E12 - {0} x{1} {2} {3} => S/ {4}")
    @CsvFileSource(resources = "/pregunta01/casos_esperados.csv", numLinesToSkip = 1)
    @DisplayName("E12 - coincide con el oráculo independiente en los 120 casos válidos")
    void coincideConOraculoIndependiente(TipoServicio tipo, int equipos, Prioridad prioridad,
                                         TipoCliente cliente, String totalEsperado) {
        assertEquals(new BigDecimal(totalEsperado), calcular(tipo, equipos, prioridad, cliente).total());
    }
}
