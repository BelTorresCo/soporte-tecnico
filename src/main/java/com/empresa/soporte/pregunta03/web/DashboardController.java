package com.empresa.soporte.pregunta03.web;

import com.empresa.soporte.pregunta03.servicio.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboard;

    public DashboardController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("resumen", dashboard.resumen());
        model.addAttribute("menu", "dashboard");
        return "dashboard";
    }
}
