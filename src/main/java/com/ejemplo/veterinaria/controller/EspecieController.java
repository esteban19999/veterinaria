package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.model.Especie;
import com.ejemplo.veterinaria.service.EspecieService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/especies")
public class EspecieController {

    private final EspecieService servicio;

    public EspecieController(EspecieService servicio) {
        this.servicio = servicio;
    }

    @ModelAttribute("clasificaciones")
    public List<String> clasificaciones() {
        return List.of("Doméstico", "Exótico", "Silvestre", "De granja", "Otro");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("especies", servicio.listar(q));
        model.addAttribute("q", q);
        return "especies/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("especie", new Especie());
        return "especies/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(e -> {
                    model.addAttribute("especie", e);
                    return "especies/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Especie no encontrada");
                    return "redirect:/especies";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("especie") Especie especie,
                          BindingResult resultado, RedirectAttributes flash) {
        if (servicio.codigoDuplicado(especie)) {
            resultado.rejectValue("codigo", "duplicado", "Ya existe una especie con este código");
        }
        if (resultado.hasErrors()) {
            return "especies/formulario";
        }
        boolean esNuevo = (especie.getId() == null);
        servicio.guardar(especie);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Especie registrada correctamente" : "Especie actualizada correctamente");
        return "redirect:/especies";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Especie eliminada correctamente");
        return "redirect:/especies";
    }
}
