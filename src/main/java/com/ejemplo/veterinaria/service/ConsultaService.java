package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Consulta;
import com.ejemplo.veterinaria.repository.ConsultaRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ConsultaService {

    private final ConsultaRepository repositorio;

    public ConsultaService(ConsultaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Consulta> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAllByOrderByFechaDesc();
        }
        return repositorio.findByNumeroFacturaContainingOrCedulaDuenoContaining(filtro, filtro);
    }

    public Optional<Consulta> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Consulta guardar(Consulta consulta) {
        return repositorio.save(consulta);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    public boolean numeroFacturaDuplicado(Consulta consulta) {
        return repositorio.findByNumeroFactura(consulta.getNumeroFactura())
                .filter(existente -> !existente.getId().equals(consulta.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }

    public BigDecimal totalIngresos() {
        return repositorio.findAll().stream()
                .map(Consulta::getCosto)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
