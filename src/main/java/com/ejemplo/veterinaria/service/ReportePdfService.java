package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Consulta;
import com.ejemplo.veterinaria.model.DetalleConsulta;
import com.ejemplo.veterinaria.model.Dueno;
import com.ejemplo.veterinaria.model.Especie;
import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.repository.ConsultaRepository;
import com.ejemplo.veterinaria.repository.DuenoRepository;
import com.ejemplo.veterinaria.repository.EspecieRepository;
import com.ejemplo.veterinaria.repository.MascotaRepository;
import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.Rectangle;
import org.openpdf.text.pdf.ColumnText;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPageEventHelper;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportePdfService {

    private static final Color PRIMARIO = new Color(13, 148, 136);
    private static final Color GRIS = new Color(243, 245, 250);
    private static final Font TITULO = FontFactory.getFont(FontFactory.HELVETICA, 16, Font.BOLD, PRIMARIO);
    private static final Font SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font CABECERA = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font NORMAL = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font NEGRITA = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DuenoRepository duenoRepositorio;
    private final EspecieRepository especieRepositorio;
    private final MascotaRepository mascotaRepositorio;
    private final ConsultaRepository consultaRepositorio;

    public ReportePdfService(DuenoRepository duenoRepositorio, EspecieRepository especieRepositorio,
                             MascotaRepository mascotaRepositorio, ConsultaRepository consultaRepositorio) {
        this.duenoRepositorio = duenoRepositorio;
        this.especieRepositorio = especieRepositorio;
        this.mascotaRepositorio = mascotaRepositorio;
        this.consultaRepositorio = consultaRepositorio;
    }

    public byte[] reporteDuenos() {
        List<Dueno> duenos = duenoRepositorio.findAll(Sort.by("apellidos"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de dueños",
                    "Listado general de propietarios registrados");
            PdfPTable tabla = tabla(new float[]{2.2f, 4.5f, 4.5f, 2.3f, 1.5f},
                    "Cédula", "Dueño", "Correo", "Teléfono", "Consultas");
            for (Dueno d : duenos) {
                celda(tabla, d.getCedula(), Element.ALIGN_LEFT);
                celda(tabla, d.getApellidos() + " " + d.getNombres(), Element.ALIGN_LEFT);
                celda(tabla, d.getEmail(), Element.ALIGN_LEFT);
                celda(tabla, d.getTelefono(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(d.getConsultas().size()), Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Total de dueños: " + duenos.size()));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de dueños", e);
        }
        return salida.toByteArray();
    }

    public byte[] reporteEspecies() {
        List<Especie> especies = especieRepositorio.findAll(Sort.by("nombre"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de especies",
                    "Especies registradas y cantidad de mascotas asociadas");
            PdfPTable tabla = tabla(new float[]{2f, 3.2f, 3f, 2f, 1.8f},
                    "Código", "Especie", "Clasificación", "Estado", "Mascotas");
            for (Especie e : especies) {
                celda(tabla, e.getCodigo(), Element.ALIGN_LEFT);
                celda(tabla, e.getNombre(), Element.ALIGN_LEFT);
                celda(tabla, e.getClasificacion(), Element.ALIGN_LEFT);
                celda(tabla, e.isActivo() ? "Activo" : "Inactivo", Element.ALIGN_CENTER);
                celda(tabla, String.valueOf(e.getMascotas().size()), Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Total de especies: " + especies.size()));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de especies", e);
        }
        return salida.toByteArray();
    }

    public byte[] reporteMascotas() {
        List<Mascota> mascotas = mascotaRepositorio.findAll(Sort.by("nombre"));
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de mascotas",
                    "Listado de pacientes veterinarios y su especie");
            PdfPTable tabla = tabla(new float[]{2f, 3.5f, 3f, 3.5f, 1.8f, 1.5f},
                    "Código", "Nombre", "Especie", "Raza", "Peso (kg)", "Edad");
            for (Mascota m : mascotas) {
                celda(tabla, m.getCodigo(), Element.ALIGN_LEFT);
                celda(tabla, m.getNombre(), Element.ALIGN_LEFT);
                celda(tabla, m.getEspecie().getNombre(), Element.ALIGN_LEFT);
                celda(tabla, m.getRaza(), Element.ALIGN_LEFT);
                celda(tabla, m.getPeso().toPlainString(), Element.ALIGN_RIGHT);
                celda(tabla, m.getEdad() + " años", Element.ALIGN_CENTER);
            }
            documento.add(tabla);
            documento.add(resumen("Total de mascotas registradas: " + mascotas.size()));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de mascotas", e);
        }
        return salida.toByteArray();
    }

    public byte[] reporteConsultas(LocalDate desde, LocalDate hasta) {
        boolean conRango = desde != null && hasta != null;
        List<Consulta> consultas = conRango
                ? consultaRepositorio.findByFechaBetweenOrderByFechaAscIdAsc(desde, hasta)
                : consultaRepositorio.findAllByOrderByFechaDescIdDesc();
        String periodo = conRango
                ? "Período: del " + desde.format(FECHA) + " al " + hasta.format(FECHA)
                : "Período: todas las consultas registradas";
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Reporte de consultas", periodo);
            PdfPTable tabla = tabla(new float[]{3.2f, 2f, 5f, 1.8f, 2.4f, 2.2f},
                    "Factura", "Fecha", "Dueño", "Mascotas", "Pago", "Total");
            BigDecimal total = BigDecimal.ZERO;
            for (Consulta c : consultas) {
                total = total.add(c.getTotal());
                celda(tabla, c.getNumeroFactura(), Element.ALIGN_LEFT);
                celda(tabla, c.getFecha().format(FECHA), Element.ALIGN_CENTER);
                celda(tabla, c.getDueno().getNombreCompleto(), Element.ALIGN_LEFT);
                celda(tabla, String.valueOf(c.getCantidadMascotas()), Element.ALIGN_CENTER);
                celda(tabla, c.getMetodoPago(), Element.ALIGN_LEFT);
                celda(tabla, dinero(c.getTotal()), Element.ALIGN_RIGHT);
            }
            documento.add(tabla);
            documento.add(resumen("Número de consultas: " + consultas.size() + "   |   Total recaudado: " + dinero(total)));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el reporte de consultas", e);
        }
        return salida.toByteArray();
    }

    public byte[] comprobanteConsulta(Long consultaId) {
        Consulta consulta = consultaRepositorio.findById(consultaId)
                .orElseThrow(() -> new ReglaNegocioException("Consulta no encontrada"));
        Dueno dueno = consulta.getDueno();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = abrir(salida, PageSize.A4, "Comprobante de atención veterinaria",
                    "Factura N.º " + consulta.getNumeroFactura());

            PdfPTable datos = new PdfPTable(new float[]{1.3f, 3f, 1.3f, 2.4f});
            datos.setWidthPercentage(100);
            dato(datos, "Dueño:", dueno.getNombreCompleto());
            dato(datos, "Fecha:", consulta.getFecha().format(FECHA));
            dato(datos, "Cédula:", dueno.getCedula());
            dato(datos, "Pago:", consulta.getMetodoPago());
            dato(datos, "Correo:", dueno.getEmail());
            dato(datos, "Teléfono:", dueno.getTelefono());
            documento.add(datos);

            PdfPTable tabla = tabla(new float[]{1.8f, 3f, 2.2f, 5f, 2f},
                    "Código", "Mascota", "Especie", "Motivo / Tratamiento", "Subtotal");
            for (DetalleConsulta d : consulta.getDetalles()) {
                celda(tabla, d.getMascota().getCodigo(), Element.ALIGN_LEFT);
                celda(tabla, d.getMascota().getNombre(), Element.ALIGN_LEFT);
                celda(tabla, d.getMascota().getEspecie().getNombre(), Element.ALIGN_LEFT);
                celda(tabla, d.getMotivo(), Element.ALIGN_LEFT);
                celda(tabla, dinero(d.getSubtotal()), Element.ALIGN_RIGHT);
            }
            documento.add(tabla);
            documento.add(resumen("TOTAL A PAGAR: " + dinero(consulta.getTotal())));
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el comprobante", e);
        }
        return salida.toByteArray();
    }

    private Document abrir(ByteArrayOutputStream salida, Rectangle tamano,
                           String titulo, String subtitulo) throws Exception {
        Document documento = new Document(tamano, 36, 36, 40, 50);
        PdfWriter writer = PdfWriter.getInstance(documento, salida);
        writer.setPageEvent(new PiePagina());
        documento.open();

        Paragraph empresa = new Paragraph("CLÍNICA VETERINARIA", SUBTITULO);
        documento.add(empresa);
        Paragraph pTitulo = new Paragraph(titulo, TITULO);
        pTitulo.setSpacingBefore(4);
        documento.add(pTitulo);
        documento.add(new Paragraph(subtitulo, SUBTITULO));
        Paragraph generado = new Paragraph("Generado: " + LocalDateTime.now().format(FECHA_HORA), SUBTITULO);
        generado.setSpacingAfter(12);
        documento.add(generado);
        return documento;
    }

    private PdfPTable tabla(float[] anchos, String... encabezados) {
        PdfPTable tabla = new PdfPTable(anchos);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(8);
        tabla.setHeaderRows(1);
        for (String texto : encabezados) {
            PdfPCell celda = new PdfPCell(new Phrase(texto, CABECERA));
            celda.setBackgroundColor(PRIMARIO);
            celda.setPadding(5);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }
        return tabla;
    }

    private void celda(PdfPTable tabla, String texto, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto == null ? "" : texto, NORMAL));
        celda.setPadding(4);
        celda.setHorizontalAlignment(alineacion);
        celda.setBorderColor(new Color(201, 209, 227));
        tabla.addCell(celda);
    }

    private void dato(PdfPTable tabla, String etiqueta, String valor) {
        PdfPCell e = new PdfPCell(new Phrase(etiqueta, NEGRITA));
        PdfPCell v = new PdfPCell(new Phrase(valor == null ? "" : valor, NORMAL));
        e.setBorder(Rectangle.NO_BORDER);
        v.setBorder(Rectangle.NO_BORDER);
        e.setBackgroundColor(GRIS);
        v.setBackgroundColor(GRIS);
        e.setPadding(4);
        v.setPadding(4);
        tabla.addCell(e);
        tabla.addCell(v);
    }

    private Paragraph resumen(String texto) {
        Paragraph p = new Paragraph(texto, NEGRITA);
        p.setAlignment(Element.ALIGN_RIGHT);
        p.setSpacingBefore(10);
        return p;
    }

    private String dinero(BigDecimal valor) {
        return "$ " + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static class PiePagina extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            Phrase texto = new Phrase("Página " + writer.getPageNumber(), SUBTITULO);
            float x = (document.left() + document.right()) / 2;
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER,
                    texto, x, document.bottom() - 20, 0);
        }
    }
}
