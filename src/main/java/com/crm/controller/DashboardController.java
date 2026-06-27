package com.crm.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Prospecto;
import com.crm.entity.Vendedor;
import com.crm.entity.Venta;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.ProspectoService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;
import com.crm.service.VentaService;

@Controller
public class DashboardController {

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private VentaService ventaService;

  @Autowired
  private UserContextService userContextService;

  @GetMapping({"/", "/dashboard"})
  public String mostrarDashboard(Model model) {
    List<Cliente> clientes = clienteService.listarTodos();
    List<Oportunidad> oportunidades = oportunidadService.listarTodos();
    List<Prospecto> prospectos = prospectoService.listarTodos();
    List<Vendedor> vendedores = vendedorService.listarTodos();
    List<Venta> ventas = ventaService.listarTodos();

    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) {
        clientes = List.of();
        oportunidades = List.of();
        prospectos = List.of();
        vendedores = List.of();
        ventas = List.of();
      } else {
        Long vendedorId = vendedorActual.getId();
        clientes = clientes.stream()
            .filter(c -> c.getVendedor() != null && vendedorId.equals(c.getVendedor().getId()))
            .toList();
        oportunidades = oportunidades.stream()
            .filter(o -> o.getVendedor() != null && vendedorId.equals(o.getVendedor().getId()))
            .toList();
        prospectos = prospectos.stream()
            .filter(p -> p.getVendedor() != null && vendedorId.equals(p.getVendedor().getId()))
            .toList();
        vendedores = List.of(vendedorActual);
        ventas = ventas.stream()
            .filter(v -> v.getVendedor() != null && vendedorId.equals(v.getVendedor().getId()))
            .toList();
      }
    }

    long clientesActivos = clientes.stream()
        .filter(c -> "Activo".equals(c.getEstado()))
        .count();

    long clientesInactivos = clientes.stream()
        .filter(c -> "Inactivo".equals(c.getEstado()))
        .count();

    long oportunidadesNuevas = oportunidades.stream()
        .filter(o -> "Nuevo".equals(o.getEstado()))
        .count();

    long oportunidadesEnNegociacion = oportunidades.stream()
        .filter(o -> "En negociación".equals(o.getEstado()))
        .count();

    long oportunidadesGanadas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .count();

    long oportunidadesPerdidas = oportunidades.stream()
        .filter(o -> "Perdido".equals(o.getEstado()))
        .count();

    long vendedoresActivos = vendedores.stream()
        .filter(v -> "Activo".equals(v.getEstado()))
        .count();

    long vendedoresInactivos = vendedores.stream()
        .filter(v -> "Inactivo".equals(v.getEstado()))
        .count();

    BigDecimal totalVentas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    BigDecimal valorPipeline = oportunidades.stream()
        .filter(o -> !"Ganado".equals(o.getEstado()) && !"Perdido".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    BigDecimal totalVentasRegistradas = ventas.stream()
        .filter(v -> !"Anulada".equals(v.getEstado()))
        .map(Venta::getMonto)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    long ventasRegistradas = ventas.size();
    long ventasFacturadas = ventas.stream()
        .filter(v -> "Facturada".equals(v.getEstado()))
        .count();

    model.addAttribute("totalClientes", clientes.size());
    model.addAttribute("clientesActivos", clientesActivos);
    model.addAttribute("clientesInactivos", clientesInactivos);
    model.addAttribute("totalOportunidades", oportunidades.size());
    model.addAttribute("oportunidadesNuevas", oportunidadesNuevas);
    model.addAttribute("oportunidadesEnNegociacion", oportunidadesEnNegociacion);
    model.addAttribute("oportunidadesGanadas", oportunidadesGanadas);
    model.addAttribute("oportunidadesPerdidas", oportunidadesPerdidas);
    model.addAttribute("totalProspectos", prospectos.size());
    model.addAttribute("totalVentas", totalVentas);
    model.addAttribute("totalVentasRegistradas", totalVentasRegistradas);
    model.addAttribute("ventasRegistradas", ventasRegistradas);
    model.addAttribute("ventasFacturadas", ventasFacturadas);
    model.addAttribute("valorPipeline", valorPipeline);
    model.addAttribute("totalVendedores", vendedores.size());
    model.addAttribute("vendedoresActivos", vendedoresActivos);
    model.addAttribute("vendedoresInactivos", vendedoresInactivos);

    return "dashboard/index";
  }
}
