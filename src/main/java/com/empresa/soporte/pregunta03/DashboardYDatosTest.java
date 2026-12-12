package com.empresa.soporte.pregunta03;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.calculo.CalculadoraCostoServicio;
import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.datos.DatosDemo;
import com.empresa.soporte.pregunta03.dto.CargaTecnico;
import com.empresa.soporte.pregunta03.dto.ResumenDashboard;
import com.empresa.soporte.pregunta03.modelo.HistorialEstado;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.servicio.DashboardService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@DisplayName("Pregunta 03 - Datos de prueba reproducibles y dashboard dinámico")
class DashboardYDatosTest extends BaseIntegracion {

    @Autowired
    private DatosDemo datosDemo;
    @Autowired
    private DashboardService dashboard;
    @Autowired
    private CalculadoraCostoServicio calculadora;

    @Test
    @DisplayName("Carga 12 clientes (≥4 corporativos), 6 técnicos (1 inactivo) y 60 solicitudes en los 6 estados")
    void cantidadesYDistribucion() {
        assertTrue(datosDemo.cargarSiVacia());

        assertEquals(12, clienteRepo.count());
        assertTrue(clienteRepo.findAll().stream().filter(c -> c.getTipo() == TipoCliente.CORPORATIVO).count() >= 4);
        assertEquals(6, tecnicoRepo.count());
        assertEquals(1, tecnicoRepo.findAll().stream().filter(t -> !t.isActivo()).count());
        assertEquals(3, tecnicoRepo.findAll().stream().map(Tecnico::getEspecialidad).distinct().count());
        assertEquals(60, solicitudRepo.count());
        for (EstadoNombre estado : EstadoNombre.values()) {
            assertTrue(solicitudRepo.countByEstado(estado) > 0, "Hay solicitudes en " + estado);
        }
        assertFalse(datosDemo.cargarSiVacia(), "No duplica datos si la base ya tiene información");
    }

    @Test
    @Transactional
    @DisplayName("Cada historial es coherente, los técnicos son compatibles y el costo coincide con la Pregunta 01")
    void historialesCoherentes() {
        datosDemo.cargarSiVacia();

        for (Solicitud s : solicitudRepo.findAll()) {
            List<HistorialEstado> h = historialRepo.findBySolicitudIdOrderByFechaCambioAscIdAsc(s.getId());
            assertNull(h.get(0).getEstadoAnterior(), s.getCodigo());
            assertEquals(EstadoNombre.REGISTRADA, h.get(0).getEstadoNuevo(), s.getCodigo());
            for (int i = 1; i < h.size(); i++) {
                assertEquals(h.get(i - 1).getEstadoNuevo(), h.get(i).getEstadoAnterior(), s.getCodigo());
                assertFalse(h.get(i).getFechaCambio().isBefore(h.get(i - 1).getFechaCambio()), s.getCodigo());
            }
            assertEquals(s.getEstado(), h.get(h.size() - 1).getEstadoNuevo(), s.getCodigo());
            if (s.getTecnico() != null) {
                assertTrue(s.getTecnico().puedeAtender(s.getTipoServicio()), s.getCodigo());
            }
            assertEquals(0, calculadora.calcular(s.aSolicitudServicio()).total().compareTo(s.getCostoTotal()), s.getCodigo());
        }
    }

    @Test
    @DisplayName("Los datos son reproducibles: dos cargas producen la misma secuencia")
    void datosReproducibles() {
        datosDemo.cargarSiVacia();
        List<String> primera = huella();
        limpiarBase();
        datosDemo.cargarSiVacia();

        assertEquals(primera, huella());
    }

    private List<String> huella() {
        List<String> lista = new ArrayList<>();
        for (Solicitud s : solicitudRepo.findAll(org.springframework.data.domain.Sort.by("fechaRegistro"))) {
            lista.add(s.getFechaRegistro() + "|" + s.getEstado() + "|" + s.getCostoTotal().toPlainString());
        }
        return lista;
    }

    @Test
    @DisplayName("El dashboard se calcula con consultas: totales, urgentes abiertas, ingresos y carga")
    void dashboardDinamico() {
        datosDemo.cargarSiVacia();

        ResumenDashboard r = dashboard.resumen();

        assertEquals(solicitudRepo.count(), r.getTotalSolicitudes());
        long sumaEstados = r.getPorEstado().values().stream().mapToLong(Long::longValue).sum();
        assertEquals(r.getTotalSolicitudes(), sumaEstados);

        long urgentesAbiertas = solicitudRepo.findAll().stream()
                .filter(s -> s.getPrioridad() != Prioridad.NORMAL && !s.esTerminal()).count();
        assertEquals(urgentesAbiertas, r.getUrgentesCriticasAbiertas());

        BigDecimal ingresos = solicitudRepo.findAll().stream()
                .filter(s -> s.getEstado() == EstadoNombre.RESUELTA)
                .map(Solicitud::getCostoTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, ingresos.compareTo(r.getIngresosResueltas()));

        long cargaTotal = r.getCargaTecnicos().stream().mapToLong(CargaTecnico::getTotal).sum();
        long abiertasConTecnico = solicitudRepo.countByEstado(EstadoNombre.ASIGNADA)
                + solicitudRepo.countByEstado(EstadoNombre.EN_ATENCION) + solicitudRepo.countByEstado(EstadoNombre.EN_ESPERA);
        assertEquals(abiertasConTecnico, cargaTotal);
        assertEquals(6, r.getCargaTecnicos().size(), "Incluye técnicos sin carga");
    }
}
