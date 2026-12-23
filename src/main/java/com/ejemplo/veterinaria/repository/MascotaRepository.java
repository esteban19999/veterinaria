package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.Mascota;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    Optional<Mascota> findByCodigo(String codigo);
    List<Mascota> findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCaseOrRazaContainingIgnoreCase(
            String codigo, String nombre, String raza);
    boolean existsByEspecieId(Long especieId);
}
