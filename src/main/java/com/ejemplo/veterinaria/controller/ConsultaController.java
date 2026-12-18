package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.model.Consulta;
import com.ejemplo.veterinaria.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService servicio;

    public ConsultaController(ConsultaService servicio) {
        this.servicio = servicio;
    }

    @ModelAttribute("metodosPago")
    public List<String> metodosPago() {
        return List.of("Efectivo", "Tarjeta", "Transferencia");
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("consultas", servicio.listar(q));
        model.addAttribute("q", q);
        return "consultas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("consulta", new Consulta());
        return "consultas/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes flash) {
        return servicio.buscarPorId(id)
                .map(c -> {
                    model.addAttribute("consulta", c);
                    return "consultas/formulario";
                })
                .orElseGet(() -> {
                    flash.addFlashAttribute("error", "Consulta no encontrada");
                    return "redirect:/consultas";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("consulta") Consulta consulta,
                          BindingResult resultado, RedirectAttributes flash) {
        if (servicio.numeroFacturaDuplicado(consulta)) {
            resultado.rejectValue("numeroFactura", "duplicado", "Ya existe una consulta con este número de factura");
        }
        if (resultado.hasErrors()) {
            return "consultas/formulario";
        }
        boolean esNuevo = (consulta.getId() == null);
        servicio.guardar(consulta);
        flash.addFlashAttribute("mensaje",
                esNuevo ? "Consulta registrada correctamente" : "Consulta actualizada correctamente");
        return "redirect:/consultas";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.eliminar(id);
        flash.addFlashAttribute("mensaje", "Consulta eliminada correctamente");
        return "redirect:/consultas";
    }
}
