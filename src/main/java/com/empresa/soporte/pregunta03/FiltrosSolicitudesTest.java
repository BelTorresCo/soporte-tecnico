package com.empresa.soporte.pregunta03;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.dto.FiltroSolicitudes;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

@DisplayName("Pregunta 03 - Filtros combinables, rango de fechas y paginación")
class FiltrosSolicitudesTest extends BaseIntegracion {

    private Cliente andina;
    private Cliente maria;
    private Tecnico ana;
    private Tecnico luis;

    @BeforeEach
    void datos() {
        andina = cliente("Comercial Andina S.A.C.", "20512345671", TipoCliente.CORPORATIVO);
        maria = cliente("María Fernández", "45781236", TipoCliente.REGULAR);
        ana = tecnico("Ana Torres", Especialidad.AMBAS, true);
        luis = tecnico("Luis Pérez", Especialidad.SOFTWARE, true);
    }

    /** Inserta directamente una solicitud con fecha, estado y técnico controlados. */
    private Solicitud insertar(Cliente cliente, Prioridad prioridad, EstadoNombre estado, Tecnico tecnico,
                               LocalDateTime fecha) {
        Solicitud s = new Solicitud("TMP-" + UUID.randomUUID(), cliente, TipoServicio.SOFTWARE, 1,
                prioridad, new BigDecimal("60.00"), fecha);
        s.setEstado(estado);
        s.setTecnico(tecnico);
        s = solicitudRepo.save(s);
        s.setCodigo(String.format("SOL-%05d", s.getId()));
        return solicitudRepo.save(s);
    }

    private Page<Solicitud> buscar(FiltroSolicitudes filtro, int pagina) {
        return solicitudService.buscar(filtro, pagina);
    }

    @Test
    @DisplayName("Filtros combinados: estado + prioridad + técnico + cliente + rango de fechas")
    void filtrosCombinados() {
        LocalDateTime base = LocalDateTime.of(2026, 11, 10, 9, 0);
        Solicitud buscada = insertar(andina, Prioridad.CRITICA, EstadoNombre.ASIGNADA, ana, base);
        insertar(andina, Prioridad.CRITICA, EstadoNombre.ASIGNADA, luis, base);              // otro técnico
        insertar(maria, Prioridad.CRITICA, EstadoNombre.ASIGNADA, ana, base);               // otro cliente
        insertar(andina, Prioridad.URGENTE, EstadoNombre.ASIGNADA, ana, base);              // otra prioridad
        insertar(andina, Prioridad.CRITICA, EstadoNombre.EN_ATENCION, ana, base);           // otro estado
        insertar(andina, Prioridad.CRITICA, EstadoNombre.ASIGNADA, ana, base.plusDays(5));  // fuera de rango

        FiltroSolicitudes filtro = new FiltroSolicitudes();
        filtro.setEstado(EstadoNombre.ASIGNADA);
        filtro.setPrioridad(Prioridad.CRITICA);
        filtro.setTecnicoId(ana.getId());
        filtro.setClienteId(andina.getId());
        filtro.setDesde(LocalDate.of(2026, 11, 9));
        filtro.setHasta(LocalDate.of(2026, 11, 11));

        Page<Solicitud> resultado = buscar(filtro, 0);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(buscada.getId(), resultado.getContent().get(0).getId());

        FiltroSolicitudes soloCliente = new FiltroSolicitudes();
        soloCliente.setClienteId(andina.getId());
        assertEquals(5, buscar(soloCliente, 0).getTotalElements());
    }

    @Test
    @DisplayName("El rango de fechas incluye los días límite completos")
    void rangoDeDiasInclusivo() {
        insertar(andina, Prioridad.NORMAL, EstadoNombre.REGISTRADA, null, LocalDateTime.of(2026, 11, 10, 0, 0));
        insertar(andina, Prioridad.NORMAL, EstadoNombre.REGISTRADA, null, LocalDateTime.of(2026, 11, 10, 23, 59, 59));
        insertar(andina, Prioridad.NORMAL, EstadoNombre.REGISTRADA, null, LocalDateTime.of(2026, 11, 11, 0, 0));
        insertar(andina, Prioridad.NORMAL, EstadoNombre.REGISTRADA, null, LocalDateTime.of(2026, 11, 9, 23, 59, 59));

        FiltroSolicitudes unDia = new FiltroSolicitudes();
        unDia.setDesde(LocalDate.of(2026, 11, 10));
        unDia.setHasta(LocalDate.of(2026, 11, 10));

        assertEquals(2, buscar(unDia, 0).getTotalElements());
    }

    @Test
    @DisplayName("Paginación de 10 registros, de la más reciente a la más antigua")
    void paginacionYOrden() {
        LocalDateTime base = LocalDateTime.of(2026, 10, 1, 8, 0);
        for (int i = 0; i < 23; i++) {
            insertar(maria, Prioridad.NORMAL, EstadoNombre.REGISTRADA, null, base.plusHours(i));
        }

        Page<Solicitud> primera = buscar(new FiltroSolicitudes(), 0);
        Page<Solicitud> ultima = buscar(new FiltroSolicitudes(), 2);

        assertEquals(10, primera.getContent().size());
        assertEquals(23, primera.getTotalElements());
        assertEquals(3, primera.getTotalPages());
        assertEquals(3, ultima.getContent().size());
        assertEquals(base.plusHours(22), primera.getContent().get(0).getFechaRegistro(), "Primero el más reciente");
        for (int i = 1; i < primera.getContent().size(); i++) {
            assertTrue(!primera.getContent().get(i).getFechaRegistro()
                    .isAfter(primera.getContent().get(i - 1).getFechaRegistro()), "Orden descendente");
        }
    }

    @Test
    @DisplayName("Una fecha inicial posterior a la final se rechaza")
    void rangoInvertidoSeRechaza() {
        FiltroSolicitudes filtro = new FiltroSolicitudes();
        filtro.setDesde(LocalDate.of(2026, 11, 20));
        filtro.setHasta(LocalDate.of(2026, 11, 10));

        assertThrows(DatosInvalidosException.class, () -> buscar(filtro, 0));
    }
}
