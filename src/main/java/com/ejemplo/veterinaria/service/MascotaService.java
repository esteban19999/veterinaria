package com.ejemplo.veterinaria.service;

import com.ejemplo.veterinaria.model.Mascota;
import com.ejemplo.veterinaria.repository.MascotaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MascotaService {

    private final MascotaRepository repositorio;

    public MascotaService(MascotaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Mascota> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repositorio.findAll(Sort.by("nombre"));
        }
        return repositorio.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrRazaContainingIgnoreCase(
                filtro, filtro, filtro);
    }

    public Optional<Mascota> buscarPorId(Long id) {
        return repositorio.findById(id);
    }

    public Mascota guardar(Mascota mascota) {
        return repositorio.save(mascota);
    }

    public void eliminar(Long id) {
        repositorio.deleteById(id);
    }

    public boolean codigoDuplicado(Mascota mascota) {
        return repositorio.findByCodigo(mascota.getCodigo())
                .filter(existente -> !existente.getId().equals(mascota.getId()))
                .isPresent();
    }

    public long contar() {
        return repositorio.count();
    }
}
