package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Especie;
import com.ejemplo.veterinaria.repository.EspecieRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EspecieService {

    private final EspecieRepository repositorio;

    public EspecieService(EspecieRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Especie> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("nombre"));
        }
        return repositorio.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(filtro, filtro);
    }

    public Optional<Especie> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Especie guardar(Especie especie) {
        return repositorio.save(especie);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    public boolean codigoDuplicado(Especie especie) {
        return repositorio.findByCodigo(especie.getCodigo())
                .filter(existente -> !existente.getId().equals(especie.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}
