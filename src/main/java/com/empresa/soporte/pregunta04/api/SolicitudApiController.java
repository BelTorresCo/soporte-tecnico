package com.empresa.soporte.pregunta04.api;

import com.empresa.soporte.pregunta03.dto.FiltroSolicitudes;
import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.dto.TransicionForm;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.servicio.SolicitudService;
import com.empresa.soporte.pregunta04.dto.HistorialRespuesta;
import com.empresa.soporte.pregunta04.dto.PaginaRespuesta;
import com.empresa.soporte.pregunta04.dto.SolicitudRespuesta;
import com.empresa.soporte.pregunta04.idempotencia.IdempotenciaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de solicitudes. Usa los MISMOS servicios que las vistas MVC (Pregunta 03), así que comparte
 * reglas de negocio, transacciones, versión optimista y base de datos.
 */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudApiController {

    private final SolicitudService solicitudes;
    private final IdempotenciaService idempotencia;

    public SolicitudApiController(SolicitudService solicitudes, IdempotenciaService idempotencia) {
        this.solicitudes = solicitudes;
        this.idempotencia = idempotencia;
    }

    /** GET /api/solicitudes?estado=&prioridad=&tecnicoId=&clienteId=&desde=&hasta=&pagina= */
    @GetMapping
    public PaginaRespuesta<SolicitudRespuesta> listar(@ModelAttribute FiltroSolicitudes filtro,
                                                      @RequestParam(name = "pagina", defaultValue = "0") int pagina) {
        Page<Solicitud> resultado = solicitudes.buscar(filtro, pagina);
        return new PaginaRespuesta<>(resultado.getContent().stream().map(SolicitudRespuesta::de).toList(),
                resultado.getNumber(), SolicitudService.TAMANIO_PAGINA, resultado.getTotalElements(),
                resultado.getTotalPages());
    }

    @GetMapping("/{id}")
    public SolicitudRespuesta obtener(@PathVariable Long id) {
        return SolicitudRespuesta.de(solicitudes.buscar(id));
    }

    @GetMapping("/{id}/historial")
    public List<HistorialRespuesta> historial(@PathVariable Long id) {
        solicitudes.buscar(id);
        return solicitudes.historial(id).stream().map(HistorialRespuesta::de).toList();
    }

    /**
     * POST /api/solicitudes con encabezado Idempotency-Key. Primera vez: 201 Created. Repetición con el
     * mismo cuerpo: 200 OK con la misma solicitud (Idempotency-Replayed: true). Misma clave y otro
     * cuerpo: 422.
     */
    @PostMapping
    public ResponseEntity<SolicitudRespuesta> registrar(
            @RequestHeader(name = "Idempotency-Key", required = false) String clave,
            @Valid @RequestBody SolicitudForm form) {
        IdempotenciaService.Resultado resultado;
        try {
            resultado = idempotencia.registrar(clave, form);
        } catch (DataIntegrityViolationException carrera) {
            // Otra petición con la misma clave se confirmó primero: esta se revirtió completa.
            resultado = idempotencia.repeticion(clave, IdempotenciaService.huella(form)).orElseThrow(() -> carrera);
        }
        SolicitudRespuesta cuerpo = SolicitudRespuesta.de(resultado.solicitud());
        if (resultado.creada()) {
            return ResponseEntity.created(URI.create("/api/solicitudes/" + cuerpo.id())).body(cuerpo);
        }
        return ResponseEntity.ok().header("Idempotency-Replayed", "true").body(cuerpo);
    }

    /** PUT: edita cliente, tipo, equipos y prioridad. Exige la versión vigente; el costo se recalcula. */
    @PutMapping("/{id}")
    public SolicitudRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody SolicitudForm form) {
        return SolicitudRespuesta.de(solicitudes.actualizar(id, form));
    }

    /** PATCH: cambio de estado (State de la Pregunta 02) + historial en la misma transacción. */
    @PatchMapping("/{id}/estado")
    public SolicitudRespuesta cambiarEstado(@PathVariable Long id, @Valid @RequestBody TransicionForm transicion) {
        return SolicitudRespuesta.de(solicitudes.cambiarEstado(id, transicion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, @RequestParam(name = "version") Long version) {
        solicitudes.eliminar(id, version);
        return ResponseEntity.noContent().build();
    }
}
