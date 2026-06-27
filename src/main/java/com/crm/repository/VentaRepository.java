package com.crm.repository;

import com.crm.entity.Venta;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VentaRepository extends JpaRepository<Venta, Long> {

  List<Venta> findAllByOrderByFechaVentaDescIdDesc();

  List<Venta> findByVendedorIdOrderByFechaVentaDescIdDesc(Long vendedorId);

  List<Venta> findByEstadoOrderByFechaVentaDescIdDesc(String estado);

  List<Venta> findByVendedorIdAndEstadoOrderByFechaVentaDescIdDesc(Long vendedorId, String estado);

  long countByEstado(String estado);

  long countByVendedorIdAndEstado(Long vendedorId, String estado);

  @Query("SELECT COALESCE(SUM(v.monto), 0) FROM Venta v WHERE v.estado != 'Anulada'")
  BigDecimal sumMontoTotal();

  @Query("SELECT COALESCE(SUM(v.monto), 0) FROM Venta v WHERE v.vendedor.id = :vendedorId AND v.estado != 'Anulada'")
  BigDecimal sumMontoTotalByVendedor(@Param("vendedorId") Long vendedorId);

  @Query("SELECT COALESCE(SUM(v.monto), 0) FROM Venta v WHERE v.estado = 'Facturada'")
  BigDecimal sumMontoFacturado();

  @Query("SELECT COALESCE(SUM(v.monto), 0) FROM Venta v WHERE v.vendedor.id = :vendedorId AND v.estado = 'Facturada'")
  BigDecimal sumMontoFacturadoByVendedor(@Param("vendedorId") Long vendedorId);

  @Query("SELECT v FROM Venta v WHERE v.fechaVenta BETWEEN :inicio AND :fin ORDER BY v.fechaVenta DESC")
  List<Venta> findByFechaVentaBetween(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

  @Query("SELECT v FROM Venta v WHERE v.vendedor.id = :vendedorId AND v.fechaVenta BETWEEN :inicio AND :fin ORDER BY v.fechaVenta DESC")
  List<Venta> findByVendedorIdAndFechaVentaBetween(
      @Param("vendedorId") Long vendedorId,
      @Param("inicio") LocalDate inicio,
      @Param("fin") LocalDate fin);

  @Query("SELECT v FROM Venta v ORDER BY v.fechaVenta DESC, v.id DESC LIMIT 10")
  List<Venta> findTop10ByOrderByFechaVentaDescIdDesc();

  @Query("SELECT v FROM Venta v WHERE v.vendedor.id = :vendedorId ORDER BY v.fechaVenta DESC, v.id DESC LIMIT 10")
  List<Venta> findTop10ByVendedorId(@Param("vendedorId") Long vendedorId);
}
