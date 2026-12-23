package com.ejemplo.veterinaria.repository;

import com.ejemplo.veterinaria.model.DetalleConsulta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetalleConsultaRepository extends JpaRepository<DetalleConsulta, Long> {
    boolean existsByMascotaId(Long mascotaId);
}
