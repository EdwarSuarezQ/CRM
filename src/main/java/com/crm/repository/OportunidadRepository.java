package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Oportunidad;

public interface OportunidadRepository extends JpaRepository<Oportunidad, Long> {

  @Query("SELECT o FROM Oportunidad o WHERE " +
         "(:nombre IS NULL OR LOWER(o.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
          "(:estado IS NULL OR o.estado.nombre = :estado) AND " +
         "(:vendedorId IS NULL OR o.vendedor.id = :vendedorId) AND " +
         "(:fechaInicio IS NULL OR o.fechaCreacion >= :fechaInicio) AND " +
         "(:fechaFin IS NULL OR o.fechaCreacion <= :fechaFin)")
  List<Oportunidad> buscar(@Param("nombre") String nombre, @Param("estado") String estado,
                           @Param("vendedorId") Long vendedorId,
                           @Param("fechaInicio") LocalDate fechaInicio,
                           @Param("fechaFin") LocalDate fechaFin);
}
