package com.ejemplo.veterinaria.controller;

import com.ejemplo.veterinaria.service.ReglaNegocioException;
import com.ejemplo.veterinaria.service.ReportePdfService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReportePdfService reportes;

    public ReporteController(ReportePdfService reportes) {
        this.reportes = reportes;
    }

    @GetMapping
    public String inicio() {
        return "reportes/index";
    }

    @GetMapping("/duenos")
    public ResponseEntity<byte[]> duenos() {
        return pdf(reportes.reporteDuenos(), "reporte-duenos.pdf");
    }

    @GetMapping("/especies")
    public ResponseEntity<byte[]> especies() {
        return pdf(reportes.reporteEspecies(), "reporte-especies.pdf");
    }

    @GetMapping("/mascotas")
    public ResponseEntity<byte[]> mascotas() {
        return pdf(reportes.reporteMascotas(), "reporte-mascotas.pdf");
    }

    @GetMapping("/consultas")
    public ResponseEntity<byte[]> consultas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return pdf(reportes.reporteConsultas(desde, hasta), "reporte-consultas.pdf");
    }

    @GetMapping("/consultas/{id}/comprobante")
    public ResponseEntity<byte[]> comprobante(@PathVariable Long id) {
        try {
            return pdf(reportes.comprobanteConsulta(id), "comprobante-consulta-" + id + ".pdf");
        } catch (ReglaNegocioException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    private ResponseEntity<byte[]> pdf(byte[] contenido, String nombreArchivo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }
}