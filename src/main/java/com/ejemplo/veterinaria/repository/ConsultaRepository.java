package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    Optional<Consulta> findByNumeroFactura(String numeroFactura);
    List<Consulta> findByNumeroFacturaContainingOrCedulaDuenoContaining(String numeroFactura, String cedulaDueno);
    List<Consulta> findAllByOrderByFechaDesc();
}
