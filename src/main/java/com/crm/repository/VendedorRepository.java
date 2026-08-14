package com.crm.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Vendedor;

public interface VendedorRepository extends JpaRepository<Vendedor, Long> {

  @Query("SELECT v FROM Vendedor v WHERE " +
         "(:nombre IS NULL OR LOWER(v.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
          "(:estado IS NULL OR v.estado.nombre = :estado)")
  List<Vendedor> buscar(@Param("nombre") String nombre, @Param("estado") String estado);
}
