package com.crm.service;

import com.crm.entity.Oportunidad;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

  private final ClienteService clienteService;
  private final OportunidadService oportunidadService;
  private final ProspectoService prospectoService;
  private final VendedorService vendedorService;
  private final TareaService tareaService;
  private final VentaService ventaService;

  public DashboardService(ClienteService clienteService, OportunidadService oportunidadService,
      ProspectoService prospectoService, VendedorService vendedorService,
      TareaService tareaService, VentaService ventaService) {
    this.clienteService = clienteService;
    this.oportunidadService = oportunidadService;
    this.prospectoService = prospectoService;
    this.vendedorService = vendedorService;
    this.tareaService = tareaService;
    this.ventaService = ventaService;
  }

  public MetricasDashboard obtenerMetricas() {
    List<com.crm.entity.Cliente> clientes = clienteService.listarTodos();
    List<Oportunidad> oportunidades = oportunidadService.listarTodos();
    List<com.crm.entity.Prospecto> prospectos = prospectoService.listarTodos();
    List<com.crm.entity.Vendedor> vendedores = vendedorService.listarTodos();

    long clientesActivos = clientes.stream().filter(c -> "Activo".equals(c.getEstado())).count();
    long clientesInactivos = clientes.stream().filter(c -> "Inactivo".equals(c.getEstado())).count();
    long oportunidadesNuevas = oportunidades.stream().filter(o -> "Nuevo".equals(o.getEstado())).count();
    long oportunidadesEnNegociacion = oportunidades.stream()
        .filter(o -> "En negociación".equals(o.getEstado())).count();
    long oportunidadesGanadas = oportunidades.stream().filter(o -> "Ganado".equals(o.getEstado())).count();
    long oportunidadesPerdidas = oportunidades.stream().filter(o -> "Perdido".equals(o.getEstado())).count();
    long vendedoresActivos = vendedores.stream().filter(v -> "Activo".equals(v.getEstado())).count();
    long vendedoresInactivos = vendedores.stream().filter(v -> "Inactivo".equals(v.getEstado())).count();

    long totalVentasCount = ventaService.listarTodos().size();

    BigDecimal valorPipeline = oportunidades.stream()
        .filter(o -> !"Ganado".equals(o.getEstado()) && !"Perdido".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    return new MetricasDashboard(
        clientes.size(), clientesActivos, clientesInactivos,
        oportunidades.size(), oportunidadesNuevas, oportunidadesEnNegociacion,
        oportunidadesGanadas, oportunidadesPerdidas,
        prospectos.size(),
        ventaService.totalVentas(), totalVentasCount, valorPipeline,
        vendedores.size(), vendedoresActivos, vendedoresInactivos,
        tareaService.contarPendientes(), tareaService.contarVencidas());
  }

  public record MetricasDashboard(
      long totalClientes, long clientesActivos, long clientesInactivos,
      long totalOportunidades, long oportunidadesNuevas, long oportunidadesEnNegociacion,
      long oportunidadesGanadas, long oportunidadesPerdidas,
      long totalProspectos,
      BigDecimal totalVentas, long totalVentasCount, BigDecimal valorPipeline,
      long totalVendedores, long vendedoresActivos, long vendedoresInactivos,
      long tareasPendientes, long tareasVencidas) {
  }
}
