package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

  List<Tarea> findByEstado(String estado);

  List<Tarea> findByVendedorId(Long vendedorId);

  List<Tarea> findByPrioridad(String prioridad);

  List<Tarea> findByFechaVencimientoBefore(LocalDate fecha);

  List<Tarea> findByEstadoAndVendedorId(String estado, Long vendedorId);
}
