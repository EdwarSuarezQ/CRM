package com.crm.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Venta;
import com.crm.repository.VentaRepository;

@Service
public class VentaService {

  @Autowired
  private VentaRepository ventaRepository;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private OportunidadService oportunidadService;

  public List<Venta> listarTodos() {
    return ventaRepository.findAll();
  }

  public Venta guardar(Venta venta) {
    if (venta.getFecha() == null) {
      venta.setFecha(LocalDate.now());
    }
    return ventaRepository.save(venta);
  }

  public Venta guardar(Venta venta, Long clienteId, Long vendedorId, Long oportunidadId) {
    venta.setCliente(clienteId != null ? clienteService.buscarPorId(clienteId) : null);
    venta.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    venta.setOportunidad(oportunidadId != null ? oportunidadService.buscarPorId(oportunidadId) : null);
    return guardar(venta);
  }

  public Venta buscarPorId(Long id) {
    return ventaRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    ventaRepository.deleteById(id);
  }

  public List<Venta> buscar(Long clienteId, Long vendedorId, String estado,
                            LocalDate fechaInicio, LocalDate fechaFin) {
    return ventaRepository.buscar(clienteId, vendedorId, estado, fechaInicio, fechaFin);
  }

  public BigDecimal totalVentas() {
    return ventaRepository.findAll().stream()
        .filter(v -> "Pagada".equals(v.getEstado()) || v.getEstado() == null)
        .map(Venta::getMonto)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
