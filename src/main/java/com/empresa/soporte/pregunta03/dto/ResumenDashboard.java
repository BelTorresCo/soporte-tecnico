package com.empresa.soporte.pregunta03.dto;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Indicadores del dashboard, todos calculados con consultas (ninguna cifra fija). */
public class ResumenDashboard {

    private final long totalSolicitudes;
    private final Map<EstadoNombre, Long> porEstado;
    private final long urgentesCriticasAbiertas;
    private final BigDecimal ingresosResueltas;
    private final long tecnicosActivos;
    private final long totalClientes;
    private final List<CargaTecnico> cargaTecnicos;
    private final List<Solicitud> ultimas;

    public ResumenDashboard(long totalSolicitudes, Map<EstadoNombre, Long> porEstado, long urgentesCriticasAbiertas,
                            BigDecimal ingresosResueltas, long tecnicosActivos, long totalClientes,
                            List<CargaTecnico> cargaTecnicos, List<Solicitud> ultimas) {
        this.totalSolicitudes = totalSolicitudes;
        this.porEstado = porEstado;
        this.urgentesCriticasAbiertas = urgentesCriticasAbiertas;
        this.ingresosResueltas = ingresosResueltas;
        this.tecnicosActivos = tecnicosActivos;
        this.totalClientes = totalClientes;
        this.cargaTecnicos = cargaTecnicos;
        this.ultimas = ultimas;
    }

    public long getAbiertas() {
        return porEstado.getOrDefault(EstadoNombre.REGISTRADA, 0L) + porEstado.getOrDefault(EstadoNombre.ASIGNADA, 0L)
                + porEstado.getOrDefault(EstadoNombre.EN_ATENCION, 0L) + porEstado.getOrDefault(EstadoNombre.EN_ESPERA, 0L);
    }

    public long getResueltas() {
        return porEstado.getOrDefault(EstadoNombre.RESUELTA, 0L);
    }

    public List<String> getEstados() {
        List<String> nombres = new ArrayList<>();
        porEstado.keySet().forEach(e -> nombres.add(e.name()));
        return nombres;
    }

    public List<Long> getValoresEstado() {
        return new ArrayList<>(porEstado.values());
    }

    public List<String> getNombresTecnicos() {
        return cargaTecnicos.stream().map(CargaTecnico::getNombre).toList();
    }

    public List<Long> getCargaAsignadas() {
        return cargaTecnicos.stream().map(CargaTecnico::getAsignadas).toList();
    }

    public List<Long> getCargaEnAtencion() {
        return cargaTecnicos.stream().map(CargaTecnico::getEnAtencion).toList();
    }

    public List<Long> getCargaEnEspera() {
        return cargaTecnicos.stream().map(CargaTecnico::getEnEspera).toList();
    }

    public long getTotalSolicitudes() {
        return totalSolicitudes;
    }

    public Map<EstadoNombre, Long> getPorEstado() {
        return porEstado;
    }

    public long getUrgentesCriticasAbiertas() {
        return urgentesCriticasAbiertas;
    }

    public BigDecimal getIngresosResueltas() {
        return ingresosResueltas;
    }

    public long getTecnicosActivos() {
        return tecnicosActivos;
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public List<CargaTecnico> getCargaTecnicos() {
        return cargaTecnicos;
    }

    public List<Solicitud> getUltimas() {
        return ultimas;
    }
}
