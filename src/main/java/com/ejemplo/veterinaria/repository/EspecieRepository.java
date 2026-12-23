package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.Especie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EspecieRepository extends JpaRepository<Especie, Long> {
    Optional<Especie> findByCodigo(String codigo);
    List<Especie> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(String codigo, String nombre);
    List<Especie> findByActivoTrueOrderByNombreAsc();
}
