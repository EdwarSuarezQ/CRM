package com.crm.service;

import com.crm.dto.ClienteReporte;
import com.crm.dto.OportunidadReporte;
import com.crm.dto.VentaReporte;
import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Vendedor;
import com.crm.mapper.ReporteMapper;
import com.crm.mapper.VentaReporteMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReporteService {

  private final ClienteService clienteService;
  private final OportunidadService oportunidadService;
  private final VendedorService vendedorService;
  private final VentaService ventaService;
  private final ReporteMapper reporteMapper;
  private final VentaReporteMapper ventaReporteMapper;

  public ReporteService(ClienteService clienteService, OportunidadService oportunidadService,
      VendedorService vendedorService, VentaService ventaService,
      ReporteMapper reporteMapper, VentaReporteMapper ventaReporteMapper) {
    this.clienteService = clienteService;
    this.oportunidadService = oportunidadService;
    this.vendedorService = vendedorService;
    this.ventaService = ventaService;
    this.reporteMapper = reporteMapper;
    this.ventaReporteMapper = ventaReporteMapper;
  }

  public List<OportunidadReporte> datosOportunidades(Long vendedorId, String estado,
      LocalDate inicio, LocalDate fin) {
    List<Oportunidad> oportunidades = oportunidadService.buscar(null, estado, vendedorId, inicio, fin);
    return oportunidades.stream().map(reporteMapper::toOportunidadDto).toList();
  }

  public List<ClienteReporte> datosClientes() {
    return clienteService.listarTodos().stream().map(reporteMapper::toClienteDto).toList();
  }

  public long contarClientesActivos() {
    return clienteService.listarTodos().stream().filter(c -> "Activo".equals(c.getEstado())).count();
  }

  public long contarClientesInactivos() {
    return clienteService.listarTodos().stream().filter(c -> "Inactivo".equals(c.getEstado())).count();
  }

  public ResumenVendedor resumenVendedor(Long vendedorId, LocalDate inicio, LocalDate fin) {
    Vendedor vendedor = vendedorService.buscarPorId(vendedorId);
    List<Oportunidad> oportunidades = oportunidadService.buscar(null, null, vendedorId, inicio, fin);
    List<Cliente> clientes = clienteService.listarTodos().stream()
        .filter(c -> c.getVendedor() != null && c.getVendedor().getId().equals(vendedorId))
        .toList();
    BigDecimal totalVentas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
    return new ResumenVendedor(vendedor, oportunidades, clientes, totalVentas);
  }

  public List<VentaReporte> datosVentasReporte() {
    return ventaService.listarTodos().stream().map(ventaReporteMapper::toDto).toList();
  }

  public record ResumenVendedor(Vendedor vendedor, List<Oportunidad> oportunidades,
      List<Cliente> clientes, BigDecimal totalVentas) {
  }
}
