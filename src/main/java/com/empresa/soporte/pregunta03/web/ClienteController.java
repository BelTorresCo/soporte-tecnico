package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta01.dominio.TipoCliente;
import com.empresa.soporte.pregunta03.dto.ClienteForm;
import com.empresa.soporte.pregunta03.excepcion.DocumentoDuplicadoException;
import com.empresa.soporte.pregunta03.excepcion.EliminacionRestringidaException;
import com.empresa.soporte.pregunta03.modelo.Cliente;
import com.empresa.soporte.pregunta03.servicio.ClienteService;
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
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clientes;

    public ClienteController(ClienteService clientes) {
        this.clientes = clientes;
    }

    @ModelAttribute("menu")
    public String menu() {
        return "clientes";
    }

    @ModelAttribute("tiposCliente")
    public TipoCliente[] tiposCliente() {
        return TipoCliente.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clientes.listar());
        model.addAttribute("solicitudes", clientes.solicitudesPorCliente());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ClienteForm());
        model.addAttribute("clienteId", null);
        return "clientes/formulario";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") ClienteForm form, BindingResult errores,
                        Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            return "clientes/formulario";
        }
        try {
            Cliente cliente = clientes.crear(form);
            redirect.addFlashAttribute("exito", "Cliente " + cliente.getNombre() + " registrado.");
            return "redirect:/clientes";
        } catch (DocumentoDuplicadoException e) {
            errores.rejectValue("documento", "duplicado", e.getMessage());
            return "clientes/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ClienteForm.desde(clientes.buscar(id)));
        model.addAttribute("clienteId", id);
        return "clientes/formulario";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm form,
                             BindingResult errores, Model model, RedirectAttributes redirect) {
        model.addAttribute("clienteId", id);
        if (errores.hasErrors()) {
            return "clientes/formulario";
        }
        try {
            clientes.actualizar(id, form);
            redirect.addFlashAttribute("exito", "Cliente actualizado.");
            return "redirect:/clientes";
        } catch (DocumentoDuplicadoException e) {
            errores.rejectValue("documento", "duplicado", e.getMessage());
            return "clientes/formulario";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            clientes.eliminar(id);
            redirect.addFlashAttribute("exito", "Cliente eliminado.");
        } catch (EliminacionRestringidaException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes";
    }
}
