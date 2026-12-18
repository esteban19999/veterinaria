package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.Dueno;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DuenoRepository extends JpaRepository<Dueno, Long> {
    Optional<Dueno> findByCedula(String cedula);
    List<Dueno> findByCedulaContainingOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCase(
            String cedula, String nombres, String apellidos);
}
