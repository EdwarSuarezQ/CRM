package com.crm.service;

import com.crm.entity.Venta;
import com.crm.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VentaService {

  @Autowired
  private VentaRepository ventaRepository;

  public List<Venta> listarTodos() {
    return ventaRepository.findAllByOrderByFechaVentaDescIdDesc();
  }

  public List<Venta> listarPorVendedor(Long vendedorId) {
    return ventaRepository.findByVendedorIdOrderByFechaVentaDescIdDesc(vendedorId);
  }

  public List<Venta> listarPorEstado(String estado) {
    return ventaRepository.findByEstadoOrderByFechaVentaDescIdDesc(estado);
  }

  public List<Venta> listarPorVendedorYEstado(Long vendedorId, String estado) {
    return ventaRepository.findByVendedorIdAndEstadoOrderByFechaVentaDescIdDesc(vendedorId, estado);
  }

  public Venta guardar(Venta venta) {
    return ventaRepository.save(venta);
  }

  public Venta buscarPorId(Long id) {
    return ventaRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    ventaRepository.deleteById(id);
  }

  // ---- Estadísticas globales (Admin/Gerente) ----

  public long contarPorEstado(String estado) {
    return ventaRepository.countByEstado(estado);
  }

  public BigDecimal sumMontoTotal() {
    return ventaRepository.sumMontoTotal();
  }

  public BigDecimal sumMontoFacturado() {
    return ventaRepository.sumMontoFacturado();
  }

  public List<Venta> listarRecientes() {
    return ventaRepository.findTop10ByOrderByFechaVentaDescIdDesc();
  }

  // ---- Estadísticas por vendedor ----

  public long contarPorVendedorYEstado(Long vendedorId, String estado) {
    return ventaRepository.countByVendedorIdAndEstado(vendedorId, estado);
  }

  public BigDecimal sumMontoTotalByVendedor(Long vendedorId) {
    return ventaRepository.sumMontoTotalByVendedor(vendedorId);
  }

  public BigDecimal sumMontoFacturadoByVendedor(Long vendedorId) {
    return ventaRepository.sumMontoFacturadoByVendedor(vendedorId);
  }

  public List<Venta> listarRecientesPorVendedor(Long vendedorId) {
    return ventaRepository.findTop10ByVendedorId(vendedorId);
  }
}
