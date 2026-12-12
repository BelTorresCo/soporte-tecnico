package com.empresa.soporte.pregunta04;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta03.datos.DatosDemo;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.repositorio.ClienteRepository;
import com.empresa.soporte.pregunta03.repositorio.HistorialEstadoRepository;
import com.empresa.soporte.pregunta03.repositorio.SolicitudRepository;
import com.empresa.soporte.pregunta03.repositorio.TecnicoRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Pregunta 04 - API REST, idempotencia y concurrencia")
class SolicitudApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DatosDemo datosDemo;
    @Autowired
    private ClienteRepository clientes;
    @Autowired
    private TecnicoRepository tecnicos;
    @Autowired
    private SolicitudRepository solicitudes;
    @Autowired
    private HistorialEstadoRepository historial;

    @BeforeEach
    void datos() {
        historial.deleteAllInBatch();
        solicitudes.deleteAllInBatch();
        tecnicos.deleteAllInBatch();
        clientes.deleteAllInBatch();
        datosDemo.cargarSiVacia();
    }

    private String cuerpo(long clienteId, int equipos) {
        return "{\"clienteId\":" + clienteId + ",\"tipoServicio\":\"HARDWARE\",\"cantidadEquipos\":" + equipos
                + ",\"prioridad\":\"CRITICA\"}";
    }

    @Test
    @DisplayName("Idempotency-Key: la repetición no duplica y una clave reutilizada con otros datos da 422")
    void idempotencia() throws Exception {
        long clienteId = clientes.findAll().get(0).getId();
        long antes = solicitudes.count();
        String clave = UUID.randomUUID().toString();

        mvc.perform(post("/api/solicitudes").header("Idempotency-Key", clave).contentType("application/json")
                        .content(cuerpo(clienteId, 7)))
                .andExpect(status().isCreated()).andExpect(content().string(containsString("\"costoTotal\":635.25")));
        mvc.perform(post("/api/solicitudes").header("Idempotency-Key", clave).contentType("application/json")
                        .content(cuerpo(clienteId, 7)))
                .andExpect(status().isOk()).andExpect(header().string("Idempotency-Replayed", "true"));
        mvc.perform(post("/api/solicitudes").header("Idempotency-Key", clave).contentType("application/json")
                        .content(cuerpo(clienteId, 2)))
                .andExpect(status().is(422));
        mvc.perform(post("/api/solicitudes").contentType("application/json").content(cuerpo(clienteId, 2)))
                .andExpect(status().is(400));

        assertEquals(antes + 1, solicitudes.count());
    }

    @Test
    @DisplayName("Validaciones del servidor y respuestas HTTP: 400, 404 y 409 por versión obsoleta")
    void respuestasHttp() throws Exception {
        long clienteId = clientes.findAll().get(0).getId();
        mvc.perform(post("/api/solicitudes").header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType("application/json").content(cuerpo(clienteId, 11)))
                .andExpect(status().is(400));
        mvc.perform(get("/api/solicitudes/999999")).andExpect(status().is(404));

        Solicitud s = solicitudes.findAll().stream().filter(x -> x.getEstado() == EstadoNombre.REGISTRADA)
                .findFirst().orElseThrow();
        String cancelar = "{\"destino\":\"CANCELADA\",\"version\":" + s.getVersion() + ",\"motivo\":\"Prueba API\"}";
        mvc.perform(patch("/api/solicitudes/" + s.getId() + "/estado").contentType("application/json").content(cancelar))
                .andExpect(status().isOk()).andExpect(content().string(containsString("CANCELADA")));
        mvc.perform(patch("/api/solicitudes/" + s.getId() + "/estado").contentType("application/json").content(cancelar))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("La API y la web comparten datos: listado paginado, filtros y dashboard")
    void consultas() throws Exception {
        mvc.perform(get("/api/solicitudes").param("estado", "RESUELTA"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("\"totalElementos\":14")));
        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("\"totalSolicitudes\":60")));
        mvc.perform(get("/api/clientes")).andExpect(status().isOk());
        mvc.perform(get("/api/tecnicos")).andExpect(status().isOk());
    }
}
