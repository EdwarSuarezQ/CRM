package com.crm.repository;

import com.crm.entity.TipoActividad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoActividadRepository extends JpaRepository<TipoActividad, Long> {
  Optional<TipoActividad> findByNombre(String nombre);
}
