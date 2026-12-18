package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Dueno;
import com.ejemplo.veterinaria.repository.DuenoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DuenoService {

    private final DuenoRepository repositorio;

    public DuenoService(DuenoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Dueno> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("apellidos"));
        }
        return repositorio.findByCedulaContainingOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(
                filtro, filtro, filtro);
    }

    public Optional<Dueno> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Dueno guardar(Dueno dueno) {
        return repositorio.save(dueno);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    public boolean cedulaDuplicado(Dueno dueno) {
        return repositorio.findByCedula(dueno.getCedula())
                .filter(existente -> !existente.getId().equals(dueno.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}
