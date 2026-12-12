package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Ayudante de presentación usado desde Thymeleaf como ${@vista...}: etiquetas legibles, colores e
 * iconos. Solo da formato; no contiene reglas de negocio.
 */
@Component("vista")
public class Vista {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String estado(EstadoNombre estado) {
        if (estado == null) {
            return "Alta";
        }
        return switch (estado) {
            case REGISTRADA -> "Registrada";
            case ASIGNADA -> "Asignada";
            case EN_ATENCION -> "En atención";
            case EN_ESPERA -> "En espera";
            case RESUELTA -> "Resuelta";
            case CANCELADA -> "Cancelada";
        };
    }

    public String claseEstado(EstadoNombre estado) {
        return estado == null ? "estado-alta" : "estado-" + estado.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public String iconoEstado(EstadoNombre estado) {
        if (estado == null) {
            return "bi-plus-circle";
        }
        return switch (estado) {
            case REGISTRADA -> "bi-inbox";
            case ASIGNADA -> "bi-person-check";
            case EN_ATENCION -> "bi-tools";
            case EN_ESPERA -> "bi-hourglass-split";
            case RESUELTA -> "bi-check2-circle";
            case CANCELADA -> "bi-x-circle";
        };
    }

    /** Etapa alcanzada en el camino principal (0 registrada … 3 resuelta); una cancelada queda en 0. */
    public int rango(EstadoNombre estado) {
        return switch (estado) {
            case REGISTRADA, CANCELADA -> 0;
            case ASIGNADA -> 1;
            case EN_ATENCION, EN_ESPERA -> 2;
            case RESUELTA -> 3;
        };
    }

    public String colorEstado(EstadoNombre estado) {
        return switch (estado) {
            case REGISTRADA -> "#64748b";
            case ASIGNADA -> "#6366f1";
            case EN_ATENCION -> "#0ea5e9";
            case EN_ESPERA -> "#f59e0b";
            case RESUELTA -> "#10b981";
            case CANCELADA -> "#ef4444";
        };
    }

    public List<String> coloresEstados() {
        return Arrays.stream(EstadoNombre.values()).map(this::colorEstado).toList();
    }

    public List<String> etiquetasEstados() {
        return Arrays.stream(EstadoNombre.values()).map(this::estado).toList();
    }

    public String prioridad(Prioridad prioridad) {
        return switch (prioridad) {
            case NORMAL -> "Normal";
            case URGENTE -> "Urgente";
            case CRITICA -> "Crítica";
        };
    }

    public String clasePrioridad(Prioridad prioridad) {
        return "prioridad-" + prioridad.name().toLowerCase(Locale.ROOT);
    }

    public String tipoServicio(TipoServicio tipo) {
        return tipo == TipoServicio.SOFTWARE ? "Software" : "Hardware";
    }

    public String iconoServicio(TipoServicio tipo) {
        return tipo == TipoServicio.SOFTWARE ? "bi-window-stack" : "bi-pc-display";
    }

    public String tipoCliente(TipoCliente tipo) {
        return tipo == TipoCliente.CORPORATIVO ? "Corporativo" : "Regular";
    }

    public String soles(BigDecimal monto) {
        if (monto == null) {
            return "S/ 0.00";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "S/ " + formato.format(monto);
    }

    /** Porcentaje legible a partir de una fracción (0.15 -> "15 %"). */
    public String porcentaje(BigDecimal fraccion) {
        return fraccion.movePointRight(2).stripTrailingZeros().toPlainString() + " %";
    }

    public String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA_HORA.format(fecha);
    }

    public String fecha(LocalDateTime fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        String primera = partes[0].substring(0, 1);
        String segunda = partes.length > 1 ? partes[1].substring(0, 1) : "";
        return (primera + segunda).toUpperCase(Locale.ROOT);
    }
}
