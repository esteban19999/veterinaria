package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Consulta;
import com.ejemplo.veterinaria.model.DetalleConsulta;
import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.repository.ConsultaRepository;
import com.ejemplo.veterinaria.repository.MascotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
public class ConsultaService {

    private final ConsultaRepository repositorio;
    private final MascotaRepository mascotaRepositorio;

    public ConsultaService(ConsultaRepository repositorio, MascotaRepository mascotaRepositorio) {
        this.repositorio = repositorio;
        this.mascotaRepositorio = mascotaRepositorio;
    }

    @Transactional(readOnly = true)
    public List<Consulta> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAllByOrderByFechaDescIdDesc();
        }
        return repositorio.findByNumeroFacturaContainingOrDuenoApellidosContainingIgnoreCaseOrDuenoCedulaContaining(
                filtro, filtro, filtro);
    }

    @Transactional(readOnly = true)
    public List<Consulta> listarPorFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            return repositorio.findAllByOrderByFechaDescIdDesc();
        }
        return repositorio.findByFechaBetweenOrderByFechaAscIdAsc(desde, hasta);
    }

    @Transactional(readOnly = true)
    public Optional<Consulta> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Consulta guardar(Consulta datos) {
        if (datos.getId() == null) {
            datos.recalcularTotal();
            return repositorio.save(datos);
        }
        Consulta consulta = obtener(datos.getId());
        consulta.setNumeroFactura(datos.getNumeroFactura());
        consulta.setFecha(datos.getFecha());
        consulta.setDueno(datos.getDueno());
        consulta.setMetodoPago(datos.getMetodoPago());
        return repositorio.save(consulta);
    }

    public void agregarDetalle(Long consultaId, Long mascotaId, String motivo, BigDecimal costo) {
        if (mascotaId == null) {
            throw new ReglaNegocioException("Seleccione una mascota");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Ingrese el motivo o tratamiento de la atención");
        }
        if (costo == null || costo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("El costo debe ser mayor que cero");
        }

        Consulta consulta = obtener(consultaId);
        Mascota mascota = mascotaRepositorio.findById(mascotaId)
                .orElseThrow(() -> new ReglaNegocioException("Mascota no encontrada"));

        consulta.agregarDetalle(new DetalleConsulta(mascota, motivo.trim(), costo));
        consulta.recalcularTotal();
    }

    public void quitarDetalle(Long consultaId, Long detalleId) {
        Consulta consulta = obtener(consultaId);
        DetalleConsulta detalle = consulta.getDetalles().stream()
                .filter(d -> d.getId().equals(detalleId))
                .findFirst()
                .orElseThrow(() -> new ReglaNegocioException("Detalle no encontrado"));

        consulta.quitarDetalle(detalle);
        consulta.recalcularTotal();
    }

    public void eliminar(Long id) {
        Consulta consulta = obtener(id);
        repositorio.delete(consulta);
    }

    @Transactional(readOnly = true)
    public boolean numeroFacturaDuplicado(Consulta consulta) {
        return repositorio.findByNumeroFactura(consulta.getNumeroFactura())
                .filter(existente -> !existente.getId().equals(consulta.getId()))
                .isPresent();
    }

    @Transactional(readOnly = true)
    public long contar() {
        return repositorio.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalIngresos() {
        return repositorio.findAll().stream()
                .map(Consulta::getTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Consulta obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("Consulta no encontrada"));
    }
}
