package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.service.MascotaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/mascotas")
public class MascotaController {

    private final MascotaService servicio;

    public MascotaController(MascotaService servicio) {
        this.servicio = servicio;
    }

    @ModelAttribute("listaEspecies")
    public List<String> listaEspecies() {
        return List.of("Canino", "Felino", "Ave", "Conejo", "Hámster", "Reptil", "Otro");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("mascotas", servicio.listar(q));
        model.addAttribute("q", q);
        return "mascotas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("mascota", new Mascota());
        return "mascotas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(m -> {
                    model.addAttribute("mascota", m);
                    return "mascotas/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Mascota no encontrada");
                    return "redirect:/mascotas";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("mascota") Mascota mascota,
                          BindingResult resultado, RedirectAttributes flash) {
        if (servicio.codigoDuplicado(mascota)) {
            resultado.rejectValue("codigo", "duplicado", "Ya existe una mascota con este código");
        }
        if (resultado.hasErrors()) {
            return "mascotas/formulario";
        }
        boolean esNuevo = (mascota.getId() == null);
        servicio.guardar(mascota);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Mascota registrada correctamente" : "Mascota actualizada correctamente");
        return "redirect:/mascotas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Mascota eliminada correctamente");
        return "redirect:/mascotas";
    }
}
