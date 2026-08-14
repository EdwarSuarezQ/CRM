package com.crm.repository;

import com.crm.entity.EstadoProspecto;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoProspectoRepository extends JpaRepository<EstadoProspecto, Long> {
  Optional<EstadoProspecto> findByNombre(String nombre);
}
