package com.crm.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.crm.entity.Venta;

public interface VentaRepository extends JpaRepository<Venta, Long> {

  @Query("SELECT v FROM Venta v WHERE " +
         "(:clienteId IS NULL OR v.cliente.id = :clienteId) AND " +
         "(:vendedorId IS NULL OR v.vendedor.id = :vendedorId) AND " +
         "(:estado IS NULL OR v.estado = :estado) AND " +
         "(:fechaInicio IS NULL OR v.fecha >= :fechaInicio) AND " +
         "(:fechaFin IS NULL OR v.fecha <= :fechaFin)")
  List<Venta> buscar(@Param("clienteId") Long clienteId,
                     @Param("vendedorId") Long vendedorId,
                     @Param("estado") String estado,
                     @Param("fechaInicio") LocalDate fechaInicio,
                     @Param("fechaFin") LocalDate fechaFin);

  List<Venta> findByOportunidadId(Long oportunidadId);
}
