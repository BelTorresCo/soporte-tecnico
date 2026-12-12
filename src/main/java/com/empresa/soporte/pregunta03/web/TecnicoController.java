package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta03.dto.TecnicoForm;
import com.empresa.soporte.pregunta03.excepcion.DatosInvalidosException;
import com.empresa.soporte.pregunta03.excepcion.EliminacionRestringidaException;
import com.empresa.soporte.pregunta03.modelo.Especialidad;
import com.empresa.soporte.pregunta03.modelo.Tecnico;
import com.empresa.soporte.pregunta03.servicio.DashboardService;
import com.empresa.soporte.pregunta03.servicio.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tecnicos")
public class TecnicoController {

    private final TecnicoService tecnicos;
    private final DashboardService dashboard;

    public TecnicoController(TecnicoService tecnicos, DashboardService dashboard) {
        this.tecnicos = tecnicos;
        this.dashboard = dashboard;
    }

    @ModelAttribute("menu")
    public String menu() {
        return "tecnicos";
    }

    @ModelAttribute("especialidades")
    public Especialidad[] especialidades() {
        return Especialidad.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cargas", dashboard.cargaPorTecnico());
        model.addAttribute("solicitudes", tecnicos.solicitudesPorTecnico());
        return "tecnicos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new TecnicoForm());
        model.addAttribute("tecnicoId", null);
        return "tecnicos/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") TecnicoForm form, BindingResult errores,
                        RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "tecnicos/formulario";
        }
        Tecnico tecnico = tecnicos.crear(form);
        redirect.addFlashAttribute("exito", "Técnico " + tecnico.getNombre() + " registrado.");
        return "redirect:/tecnicos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", TecnicoForm.desde(tecnicos.buscar(id)));
        model.addAttribute("tecnicoId", id);
        return "tecnicos/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") TecnicoForm form,
                             BindingResult errores, Model model, RedirectAttributes redirect) {
        model.addAttribute("tecnicoId", id);
        if (errores.hasErrors()) {
            return "tecnicos/formulario";
        }
        try {
            tecnicos.actualizar(id, form);
            redirect.addFlashAttribute("exito", "Técnico actualizado.");
            return "redirect:/tecnicos";
        } catch (DatosInvalidosException e) {
            errores.rejectValue("especialidad", "conflicto", e.getMessage());
            return "tecnicos/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            tecnicos.eliminar(id);
            redirect.addFlashAttribute("exito", "Técnico eliminado.");
        } catch (EliminacionRestringidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tecnicos";
    }
}
