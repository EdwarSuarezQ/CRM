package com.crm.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

  @Query("SELECT c FROM Cliente c WHERE " +
         "(:nombre IS NULL OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
          "(:estado IS NULL OR c.estado.nombre = :estado) AND " +
         "(:vendedorId IS NULL OR c.vendedor.id = :vendedorId)")
  List<Cliente> buscar(@Param("nombre") String nombre, @Param("estado") String estado, @Param("vendedorId") Long vendedorId);
}
