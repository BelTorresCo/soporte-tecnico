package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta01.dominio.Prioridad;
import com.empresa.soporte.pregunta01.dominio.SolicitudInvalidaException;
import com.empresa.soporte.pregunta01.dominio.TipoServicio;
import com.empresa.soporte.pregunta02.atencion.DatosTransicionInvalidosException;
import com.empresa.soporte.pregunta02.atencion.EstadoNombre;
import com.empresa.soporte.pregunta02.atencion.TransicionNoPermitidaException;
import com.empresa.soporte.pregunta03.dto.FiltroSolicitudes;
import com.empresa.soporte.pregunta03.dto.SolicitudForm;
import com.empresa.soporte.pregunta03.dto.TransicionForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.excepcion.ReglaNegocioException;
import com.empresa.soporte.pregunta03.modelo.Solicitud;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.servicio.ClienteService;
import com.empresa.soporte.pregunta03.servicio.SolicitudService;
import com.empresa.soporte.pregunta03.servicio.TecnicoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/solicitudes")
public class SolicitudController {

    static final String MENSAJE_CONCURRENCIA =
            "Otro usuario modificó la solicitud al mismo tiempo. Recargue la página e intente de nuevo.";

    private final SolicitudService solicitudes;
    private final ClienteService clientes;
    private final TecnicoService tecnicos;
    private final Vista vista;

    public SolicitudController(SolicitudService solicitudes, ClienteService clientes, TecnicoService tecnicos,
                               Vista vista) {
        this.solicitudes = solicitudes;
        this.clientes = clientes;
        this.tecnicos = tecnicos;
        this.vista = vista;
    }

    @ModelAttribute("menu")
    public String menu() {
        return "solicitudes";
    }

    @GetMapping
    public String listar(@ModelAttribute("filtro") FiltroSolicitudes filtro,
                         @RequestParam(name = "pagina", defaultValue = "0") int pagina, Model model) {
        model.addAttribute("estados", EstadoNombre.values());
        model.addAttribute("prioridades", Prioridad.values());
        model.addAttribute("clientes", clientes.listar());
        model.addAttribute("tecnicos", tecnicos.listar());
        try {
            Page<Solicitud> resultado = solicitudes.buscar(filtro, pagina);
            model.addAttribute("pagina", resultado);
        } catch (DatosInvalidosException e) {
            model.addAttribute("pagina", Page.empty());
            model.addAttribute("error", e.getMessage());
        }
        return "solicitudes/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("form", new SolicitudForm());
        return formulario(model, null);
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("form") SolicitudForm form, BindingResult errores,
                            Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(model, null);
        }
        try {
            Solicitud solicitud = solicitudes.registrar(form);
            redirect.addFlashAttribute("exito", "Solicitud " + solicitud.getCodigo() + " registrada. Costo: "
                    + vista.soles(solicitud.getCostoTotal()) + ".");
            return "redirect:/solicitudes/" + solicitud.getId();
        } catch (SolicitudInvalidaException | ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, null);
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Solicitud solicitud = solicitudes.buscar(id);
        model.addAttribute("s", solicitud);
        model.addAttribute("historial", solicitudes.historial(id));
        model.addAttribute("desglose", solicitudes.desglose(solicitud));
        model.addAttribute("acciones", AccionTransicion.para(solicitud.getEstado(), solicitudes.destinosPermitidos(solicitud)));
        List<Tecnico> asignables = tecnicos.asignablesPara(solicitud.getTipoServicio());
        Set<Long> idsAsignables = asignables.stream().map(Tecnico::getId).collect(Collectors.toSet());
        model.addAttribute("tecnicosAsignables", asignables);
        // Se muestran también para poder demostrar que el SERVIDOR rechaza la asignación incompatible.
        model.addAttribute("tecnicosNoDisponibles", tecnicos.listar().stream()
                .filter(t -> !idsAsignables.contains(t.getId())).toList());
        return "solicitudes/detalle";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Solicitud solicitud = solicitudes.buscar(id);
        if (solicitud.esTerminal()) {
            redirect.addFlashAttribute("error", "Una solicitud " + vista.estado(solicitud.getEstado()).toLowerCase()
                    + " no se puede editar.");
            return "redirect:/solicitudes/" + id;
        }
        model.addAttribute("form", SolicitudForm.desde(solicitud));
        return formulario(model, solicitud);
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") SolicitudForm form,
                             BindingResult errores, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return formulario(model, solicitudes.buscar(id));
        }
        try {
            Solicitud solicitud = solicitudes.actualizar(id, form);
            redirect.addFlashAttribute("exito", "Solicitud actualizada. Nuevo costo: "
                    + vista.soles(solicitud.getCostoTotal()) + ".");
            return "redirect:/solicitudes/" + id;
        } catch (SolicitudInvalidaException | ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            return formulario(model, solicitudes.buscar(id));
        } catch (OptimisticLockingFailureException e) {
            model.addAttribute("error", MENSAJE_CONCURRENCIA);
            return formulario(model, solicitudes.buscar(id));
        }
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @Valid @ModelAttribute TransicionForm transicion,
                                BindingResult errores, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            redirect.addFlashAttribute("error", errores.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/solicitudes/" + id;
        }
        try {
            Solicitud solicitud = solicitudes.cambiarEstado(id, transicion);
            redirect.addFlashAttribute("exito", "La solicitud " + solicitud.getCodigo() + " pasó a "
                    + vista.estado(solicitud.getEstado()) + ".");
        } catch (TransicionNoPermitidaException | DatosTransicionInvalidosException | ReglaNegocioException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (OptimisticLockingFailureException e) {
            redirect.addFlashAttribute("error", MENSAJE_CONCURRENCIA);
        }
        return "redirect:/solicitudes/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(name = "version", required = false) Long version,
                           RedirectAttributes redirect) {
        try {
            solicitudes.eliminar(id, version);
            redirect.addFlashAttribute("exito", "Solicitud eliminada.");
            return "redirect:/solicitudes";
        } catch (ReglaNegocioException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/solicitudes/" + id;
        }
    }

    private String formulario(Model model, Solicitud solicitud) {
        model.addAttribute("solicitud", solicitud);
        model.addAttribute("clientes", clientes.listar());
        model.addAttribute("tipos", TipoServicio.values());
        model.addAttribute("prioridades", Prioridad.values());
        return "solicitudes/formulario";
    }
}
