package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

  @Query("SELECT t FROM Tarea t WHERE t.estado.nombre = :estado")
  List<Tarea> findByEstado(@Param("estado") String estado);

  List<Tarea> findByVendedorId(Long vendedorId);

  @Query("SELECT t FROM Tarea t WHERE t.prioridad.nombre = :prioridad")
  List<Tarea> findByPrioridad(@Param("prioridad") String prioridad);

  List<Tarea> findByFechaVencimientoBefore(LocalDate fecha);

  @Query("SELECT t FROM Tarea t WHERE t.estado.nombre = :estado AND t.vendedor.id = :vendedorId")
  List<Tarea> findByEstadoAndVendedorId(@Param("estado") String estado, @Param("vendedorId") Long vendedorId);
}
