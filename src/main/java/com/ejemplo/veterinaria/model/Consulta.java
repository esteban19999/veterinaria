package com.ejemplo.veterinaria.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "consultas")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de factura es obligatorio")
    @Pattern(regexp = "\\d{3}-\\d{3}-\\d{9}", message = "Formato: 001-001-000000001")
    @Column(nullable = false, unique = true, length = 17)
    private String numeroFactura;

    @NotNull(message = "La fecha es obligatoria")
    @PastOrPresent(message = "La fecha no puede ser futura")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "Seleccione un dueño")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dueno_id", nullable = false)
    private Dueno dueno;

    @NotBlank(message = "Seleccione el método de pago")
    @Column(nullable = false, length = 20)
    private String metodoPago;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "consulta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleConsulta> detalles = new ArrayList<>();

    public Consulta() {}

    public void agregarDetalle(DetalleConsulta detalle) {
        detalles.add(detalle);
        detalle.setConsulta(this);
    }

    public void quitarDetalle(DetalleConsulta detalle) {
        detalles.remove(detalle);
        detalle.setConsulta(null);
    }

    public void recalcularTotal() {
        total = detalles.stream()
                .map(DetalleConsulta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCantidadMascotas() {
        return detalles.size();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public Dueno getDueno() { return dueno; }
    public void setDueno(Dueno dueno) { this.dueno = dueno; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<DetalleConsulta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleConsulta> detalles) { this.detalles = detalles; }
}
