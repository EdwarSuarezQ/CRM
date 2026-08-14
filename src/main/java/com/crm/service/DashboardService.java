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
    return obtenerMetricas(null);
  }

  public MetricasDashboard obtenerMetricas(Long vendedorId) {
    List<com.crm.entity.Cliente> todosClientes = clienteService.listarTodos();
    List<Oportunidad> todasOportunidades = oportunidadService.listarTodos();
    List<com.crm.entity.Prospecto> todosProspectos = prospectoService.listarTodos();
    List<com.crm.entity.Vendedor> vendedores = vendedorService.listarTodos();

    List<com.crm.entity.Cliente> clientes = (vendedorId == null)
        ? todosClientes
        : todosClientes.stream().filter(c -> c.getVendedor() != null
            && c.getVendedor().getId().equals(vendedorId)).toList();
    List<Oportunidad> oportunidades = (vendedorId == null)
        ? todasOportunidades
        : todasOportunidades.stream().filter(o -> o.getVendedor() != null
            && o.getVendedor().getId().equals(vendedorId)).toList();
    List<com.crm.entity.Prospecto> prospectos = (vendedorId == null)
        ? todosProspectos
        : todosProspectos.stream().filter(p -> p.getVendedor() != null
            && p.getVendedor().getId().equals(vendedorId)).toList();

    long clientesActivos = clienteService.contarPorEstado(clientes, "Activo");
    long clientesInactivos = clienteService.contarPorEstado(clientes, "Inactivo");
    long oportunidadesNuevas = oportunidades.stream()
        .filter(o -> o.getEstado() != null && "Nuevo".equals(o.getEstado().getNombre())).count();
    long oportunidadesEnNegociacion = oportunidades.stream()
        .filter(o -> o.getEstado() != null && "En negociación".equals(o.getEstado().getNombre())).count();
    long oportunidadesGanadas = oportunidades.stream()
        .filter(o -> o.getEstado() != null && "Ganado".equals(o.getEstado().getNombre())).count();
    long oportunidadesPerdidas = oportunidades.stream()
        .filter(o -> o.getEstado() != null && "Perdido".equals(o.getEstado().getNombre())).count();
    long vendedoresActivos = vendedores.stream()
        .filter(v -> v.getEstado() != null && "Activo".equals(v.getEstado().getNombre())).count();
    long vendedoresInactivos = vendedores.stream()
        .filter(v -> v.getEstado() != null && "Inactivo".equals(v.getEstado().getNombre())).count();

    long totalVentasCount = ventaService.listarTodos().size();

    BigDecimal valorPipeline = oportunidades.stream()
        .filter(o -> o.getEstado() != null && !"Ganado".equals(o.getEstado().getNombre())
            && !"Perdido".equals(o.getEstado().getNombre()))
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
