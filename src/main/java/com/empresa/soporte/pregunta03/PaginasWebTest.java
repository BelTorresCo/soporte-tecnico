package com.empresa.soporte.pregunta03;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.datos.DatosDemo;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
@DisplayName("Pregunta 03 - Vistas Thymeleaf")
class PaginasWebTest extends BaseIntegracion {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DatosDemo datosDemo;

    @BeforeEach
    void cargarDatos() {
        datosDemo.cargarSiVacia();
    }

    @Test
    @DisplayName("Todas las páginas principales se renderizan")
    void paginasPrincipales() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("dashboard"))
                .andExpect(content().string(containsString("Distribución por estado")));
        mvc.perform(get("/solicitudes")).andExpect(status().isOk()).andExpect(content().string(containsString("página 1 de 6")));
        mvc.perform(get("/solicitudes/nueva")).andExpect(status().isOk());
        mvc.perform(get("/clientes")).andExpect(status().isOk());
        mvc.perform(get("/clientes/nuevo")).andExpect(status().isOk());
        mvc.perform(get("/tecnicos")).andExpect(status().isOk());
        mvc.perform(get("/tecnicos/nuevo")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("El detalle de cada estado se renderiza con su historial")
    void detalles() throws Exception {
        for (Solicitud s : solicitudRepo.findAll()) {
            mvc.perform(get("/solicitudes/" + s.getId())).andExpect(status().isOk())
                    .andExpect(content().string(containsString(s.getCodigo())));
        }
    }

    @Test
    @DisplayName("Los filtros combinados se aplican desde la URL")
    void filtrosDesdeLaUrl() throws Exception {
        mvc.perform(get("/solicitudes").param("estado", "RESUELTA").param("prioridad", "CRITICA")
                        .param("desde", "2026-10-01").param("hasta", "2026-12-31"))
                .andExpect(status().isOk());
        mvc.perform(get("/solicitudes").param("desde", "2026-12-31").param("hasta", "2026-10-01"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("no puede ser posterior")));
    }

    @Test
    @DisplayName("El servidor valida el formulario y rechaza documentos duplicados")
    void validacionDelServidor() throws Exception {
        mvc.perform(post("/clientes").param("nombre", "X").param("documento", "123").param("correo", "no-es-correo")
                        .param("tipo", "REGULAR"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("DNI de 8 dígitos")));
        mvc.perform(post("/clientes").param("nombre", "Copia").param("documento", "20512345671")
                        .param("correo", "copia@example.com").param("tipo", "CORPORATIVO"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ya existe un cliente")));
    }

    @Test
    @DisplayName("Desde el formulario web, el servidor rechaza una asignación incompatible y una versión obsoleta")
    void rechazosDelServidorDesdeLaWeb() throws Exception {
        Solicitud s = solicitudRepo.findAll().stream()
                .filter(x -> x.getEstado() == EstadoNombre.REGISTRADA).findFirst().orElseThrow();
        Especialidad otra = s.getTipoServicio() == TipoServicio.SOFTWARE ? Especialidad.HARDWARE : Especialidad.SOFTWARE;
        Tecnico incompatible = tecnicoRepo.findAll().stream()
                .filter(t -> t.isActivo() && t.getEspecialidad() == otra).findFirst().orElseThrow();
        Tecnico inactivo = tecnicoRepo.findAll().stream().filter(t -> !t.isActivo()).findFirst().orElseThrow();
        String version = String.valueOf(s.getVersion());

        mvc.perform(post("/solicitudes/" + s.getId() + "/estado").param("destino", "ASIGNADA")
                        .param("version", version).param("tecnicoId", String.valueOf(incompatible.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("no es compatible")));
        mvc.perform(post("/solicitudes/" + s.getId() + "/estado").param("destino", "ASIGNADA")
                        .param("version", version).param("tecnicoId", String.valueOf(inactivo.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("inactivo")));
        mvc.perform(post("/solicitudes/" + s.getId() + "/estado").param("destino", "CANCELADA")
                        .param("version", String.valueOf(s.getVersion() - 1)).param("motivo", "Prueba"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", containsString("modificada por otro usuario")));

        assertEquals(EstadoNombre.REGISTRADA, solicitudRepo.findById(s.getId()).orElseThrow().getEstado());
        assertEquals(1, historialRepo.countBySolicitudId(s.getId()));
    }

    @Test
    @DisplayName("Una solicitud inexistente responde 404")
    void inexistente() throws Exception {
        mvc.perform(get("/solicitudes/999999")).andExpect(status().isNotFound());
    }
}
