package com.empresa.soporte.pregunta01.presentacion;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.calculo.ReglasTarifarias;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.SolicitudServicio;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta01.validacion.ValidadorSolicitud;

/**
 * Demostración por consola (único punto que escribe en System.out).
 * En NetBeans: clic derecho sobre esta clase -> Run File (Shift+F6).
 */
public final class DemoPregunta01 {

    private DemoPregunta01() {
    }

    public static void main(String[] args) {
        CalculadoraCostoServicio calculadora =
                new CalculadoraCostoServicio(new ValidadorSolicitud(), ReglasTarifarias.vigentes());
        FormateadorDesglose formateador = new FormateadorDesglose();

        SolicitudServicio[] solicitudes = {
            new SolicitudServicio(TipoServicio.HARDWARE, 7, Prioridad.CRITICA, TipoCliente.CORPORATIVO),
            new SolicitudServicio(TipoServicio.SOFTWARE, 3, Prioridad.URGENTE, TipoCliente.REGULAR),
            new SolicitudServicio(TipoServicio.HARDWARE, 3, Prioridad.URGENTE, TipoCliente.CORPORATIVO),
            new SolicitudServicio(TipoServicio.SOFTWARE, 0, null, TipoCliente.REGULAR)
        };

        for (SolicitudServicio solicitud : solicitudes) {
            try {
                System.out.println(formateador.formatear(calculadora.calcular(solicitud)));
            } catch (SolicitudInvalidaException e) {
                System.out.println("Solicitud rechazada:");
                e.getErrores().forEach(error -> System.out.println("  - " + error));
                System.out.println();
            }
        }
    }
}
