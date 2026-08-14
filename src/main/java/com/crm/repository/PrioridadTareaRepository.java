package com.crm.repository;

import com.crm.entity.PrioridadTarea;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrioridadTareaRepository extends JpaRepository<PrioridadTarea, Long> {
  Optional<PrioridadTarea> findByNombre(String nombre);
}
