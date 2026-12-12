package com.empresa.soporte.pregunta04.dto;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.CargaTecnico;
import com.empresa.soporte.pregunta03.dto.ResumenDashboard;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardRespuesta(long totalSolicitudes, Map<EstadoNombre, Long> porEstado,
                                 long urgentesCriticasAbiertas, BigDecimal ingresosResueltas,
                                 List<CargaTecnico> cargaTecnicos) {

    public static DashboardRespuesta de(ResumenDashboard r) {
        return new DashboardRespuesta(r.getTotalSolicitudes(), r.getPorEstado(), r.getUrgentesCriticasAbiertas(),
                r.getIngresosResueltas(), r.getCargaTecnicos());
    }
}
