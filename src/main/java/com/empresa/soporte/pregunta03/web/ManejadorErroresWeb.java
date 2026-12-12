package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta03.excepcion.RecursoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Errores de las vistas MVC (las rutas de la API de la Pregunta 04 tendrán su propio manejador). */
@ControllerAdvice(basePackageClasses = ManejadorErroresWeb.class)
public class ManejadorErroresWeb {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String noEncontrado(RecursoNoEncontradoException e, Model model) {
        model.addAttribute("status", 404);
        model.addAttribute("titulo", "No encontrado");
        model.addAttribute("mensaje", e.getMessage());
        return "error";
    }
}
