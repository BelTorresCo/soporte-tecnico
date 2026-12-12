package com.empresa.soporte.pregunta04.api;

import com.empresa.soporte.pregunta03.dto.ClienteForm;
import com.empresa.soporte.pregunta03.servicio.ClienteService;
import com.empresa.soporte.pregunta03.servicio.DashboardService;
import com.empresa.soporte.pregunta03.servicio.TecnicoService;
import com.empresa.soporte.pregunta04.dto.ClienteRespuesta;
import com.empresa.soporte.pregunta04.dto.DashboardRespuesta;
import com.empresa.soporte.pregunta04.dto.TecnicoRespuesta;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Clientes, técnicos y dashboard por API, con los mismos servicios de la web. */
@RestController
@RequestMapping("/api")
public class CatalogoApiController {

    private final ClienteService clientes;
    private final TecnicoService tecnicos;
    private final DashboardService dashboard;

    public CatalogoApiController(ClienteService clientes, TecnicoService tecnicos, DashboardService dashboard) {
        this.clientes = clientes;
        this.tecnicos = tecnicos;
        this.dashboard = dashboard;
    }

    @GetMapping("/clientes")
    public List<ClienteRespuesta> clientes() {
        return clientes.listar().stream().map(ClienteRespuesta::de).toList();
    }

    @GetMapping("/clientes/{id}")
    public ClienteRespuesta cliente(@PathVariable Long id) {
        return ClienteRespuesta.de(clientes.buscar(id));
    }

    @PostMapping("/clientes")
    public ResponseEntity<ClienteRespuesta> crearCliente(@Valid @RequestBody ClienteForm form) {
        ClienteRespuesta cuerpo = ClienteRespuesta.de(clientes.crear(form));
        return ResponseEntity.created(URI.create("/api/clientes/" + cuerpo.id())).body(cuerpo);
    }

    @PutMapping("/clientes/{id}")
    public ClienteRespuesta actualizarCliente(@PathVariable Long id, @Valid @RequestBody ClienteForm form) {
        return ClienteRespuesta.de(clientes.actualizar(id, form));
    }

    @DeleteMapping("/clientes/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        clientes.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tecnicos")
    public List<TecnicoRespuesta> tecnicos() {
        return tecnicos.listar().stream().map(TecnicoRespuesta::de).toList();
    }

    @GetMapping("/dashboard")
    public DashboardRespuesta dashboard() {
        return DashboardRespuesta.de(dashboard.resumen());
    }
}
