package com.crm.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.ActividadComercial;

public interface ActividadComercialRepository extends JpaRepository<ActividadComercial, Long> {

  @Query("SELECT a FROM ActividadComercial a WHERE " +
          "(:tipo IS NULL OR a.tipo.nombre = :tipo) AND " +
         "(:vendedorId IS NULL OR a.vendedor.id = :vendedorId) AND " +
         "(:fechaInicio IS NULL OR a.fecha >= :fechaInicio) AND " +
         "(:fechaFin IS NULL OR a.fecha <= :fechaFin)")
  List<ActividadComercial> buscar(@Param("tipo") String tipo, @Param("vendedorId") Long vendedorId,
                                  @Param("fechaInicio") LocalDateTime fechaInicio,
                                  @Param("fechaFin") LocalDateTime fechaFin);
}
