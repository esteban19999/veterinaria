package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.model.Dueno;
import com.ejemplo.veterinaria.service.DuenoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/duenos")
public class DuenoController {

    private final DuenoService servicio;

    public DuenoController(DuenoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("duenos", servicio.listar(q));
        model.addAttribute("q", q);
        return "duenos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("dueno", new Dueno());
        return "duenos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(d -> {
                    model.addAttribute("dueno", d);
                    return "duenos/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Dueño no encontrado");
                    return "redirect:/duenos";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("dueno") Dueno dueno,
                          BindingResult resultado, RedirectAttributes flash) {
        if (servicio.cedulaDuplicado(dueno)) {
            resultado.rejectValue("cedula", "duplicado", "Ya existe un dueño con esta cédula");
        }
        if (resultado.hasErrors()) {
            return "duenos/formulario";
        }
        boolean esNuevo = (dueno.getId() == null);
        servicio.guardar(dueno);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Dueño registrado correctamente" : "Dueño actualizado correctamente");
        return "redirect:/duenos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Dueño eliminado correctamente");
        return "redirect:/duenos";
    }
}
