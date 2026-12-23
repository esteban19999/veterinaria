package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    Optional<Consulta> findByNumeroFactura(String numeroFactura);
    List<Consulta> findAllByOrderByFechaDescIdDesc();
    List<Consulta> findByNumeroFacturaContainingOrDuenoApellidosContainingIgnoreCaseOrDuenoCedulaContaining(
            String numeroFactura, String apellidos, String cedula);
    List<Consulta> findByFechaBetweenOrderByFechaAscIdAsc(LocalDate desde, LocalDate hasta);
    boolean existsByDuenoId(Long duenoId);
}
