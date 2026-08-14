package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Prospecto;

public interface ProspectoRepository extends JpaRepository<Prospecto, Long> {

  @Query("SELECT p FROM Prospecto p WHERE " +
         "(:nombre IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
          "(:estado IS NULL OR p.estado.nombre = :estado) AND " +
         "(:vendedorId IS NULL OR p.vendedor.id = :vendedorId) AND " +
         "(:fechaInicio IS NULL OR p.fechaContacto >= :fechaInicio) AND " +
         "(:fechaFin IS NULL OR p.fechaContacto <= :fechaFin)")
  List<Prospecto> buscar(@Param("nombre") String nombre, @Param("estado") String estado,
                         @Param("vendedorId") Long vendedorId,
                         @Param("fechaInicio") LocalDate fechaInicio,
                         @Param("fechaFin") LocalDate fechaFin);
}
