package com.empresa.soporte.pregunta03.servicio;

import com.empresa.soporte.pregunta01.calculo.Dinero;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.CargaTecnico;
import com.empresa.soporte.pregunta03.dto.ResumenDashboard;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Indicadores del dashboard calculados con consultas a la base (sin cifras fijas). */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    static final List<EstadoNombre> ABIERTAS_CON_TECNICO =
            List.of(EstadoNombre.ASIGNADA, EstadoNombre.EN_ATENCION, EstadoNombre.EN_ESPERA);
    static final List<EstadoNombre> TERMINALES = List.of(EstadoNombre.RESUELTA, EstadoNombre.CANCELADA);

    private final SolicitudRepository solicitudes;
    private final TecnicoRepository tecnicos;
    private final ClienteRepository clientes;

    public DashboardService(SolicitudRepository solicitudes, TecnicoRepository tecnicos, ClienteRepository clientes) {
        this.solicitudes = solicitudes;
        this.tecnicos = tecnicos;
        this.clientes = clientes;
    }

    public ResumenDashboard resumen() {
        Map<EstadoNombre, Long> porEstado = new LinkedHashMap<>();
        for (EstadoNombre estado : EstadoNombre.values()) {
            porEstado.put(estado, solicitudes.countByEstado(estado));
        }
        long urgentes = solicitudes.countByPrioridadInAndEstadoNotIn(
                List.of(Prioridad.URGENTE, Prioridad.CRITICA), TERMINALES);
        BigDecimal suma = solicitudes.sumarCostoPorEstado(EstadoNombre.RESUELTA);
        BigDecimal ingresos = Dinero.redondear(suma != null ? suma : BigDecimal.ZERO);

        return new ResumenDashboard(solicitudes.count(), porEstado, urgentes, ingresos,
                tecnicos.countByActivoTrue(), clientes.count(), cargaPorTecnico(),
                solicitudes.findTop5ByOrderByFechaRegistroDescIdDesc());
    }

    /** Asignadas, en atención y en espera de cada técnico (incluye a los que no tienen carga). */
    public List<CargaTecnico> cargaPorTecnico() {
        Map<Long, CargaTecnico> mapa = new LinkedHashMap<>();
        for (Tecnico tecnico : tecnicos.findAllByOrderByNombreAsc()) {
            mapa.put(tecnico.getId(), new CargaTecnico(tecnico.getId(), tecnico.getNombre(),
                    tecnico.getEspecialidad(), tecnico.isActivo()));
        }
        for (Object[] fila : solicitudes.contarCargaPorTecnico(ABIERTAS_CON_TECNICO)) {
            CargaTecnico carga = mapa.get(((Number) fila[0]).longValue());
            if (carga != null) {
                carga.sumar((EstadoNombre) fila[1], ((Number) fila[2]).longValue());
            }
        }
        return new ArrayList<>(mapa.values());
    }
}
