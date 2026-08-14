package com.crm.repository;

import com.crm.entity.EstadoTarea;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoTareaRepository extends JpaRepository<EstadoTarea, Long> {
  Optional<EstadoTarea> findByNombre(String nombre);
}
