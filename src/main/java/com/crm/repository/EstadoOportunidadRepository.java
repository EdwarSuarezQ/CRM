package com.crm.repository;

import com.crm.entity.EstadoOportunidad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoOportunidadRepository extends JpaRepository<EstadoOportunidad, Long> {
  Optional<EstadoOportunidad> findByNombre(String nombre);
}
