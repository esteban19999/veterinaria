package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final EspecieService especieService;
    private final MascotaService mascotaService;
    private final DuenoService duenoService;
    private final ConsultaService consultaService;

    public InicioController(EspecieService especieService, MascotaService mascotaService,
                            DuenoService duenoService, ConsultaService consultaService) {
        this.especieService = especieService;
        this.mascotaService = mascotaService;
        this.duenoService = duenoService;
        this.consultaService = consultaService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("totalEspecies", especieService.contar());
        model.addAttribute("totalMascotas", mascotaService.contar());
        model.addAttribute("totalDuenos", duenoService.contar());
        model.addAttribute("totalConsultas", consultaService.contar());
        model.addAttribute("totalIngresos", consultaService.totalIngresos());
        return "index";
    }
}
