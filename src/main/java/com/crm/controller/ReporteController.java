package com.crm.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Vendedor;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.VendedorService;

@Controller
public class ReporteController {

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/reportes")
  public String mostrarReportes(Model model) {
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "reportes/index";
  }

  @GetMapping("/reportes/oportunidades")
  public String reporteOportunidades(
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      Model model) {

    List<Oportunidad> oportunidades = oportunidadService.listarTodos();

    if (vendedorId != null) {
      oportunidades = oportunidades.stream()
          .filter(o -> o.getVendedor() != null && o.getVendedor().getId().equals(vendedorId))
          .toList();
    }

    if (estado != null && !estado.isEmpty()) {
      oportunidades = oportunidades.stream()
          .filter(o -> o.getEstado() != null && o.getEstado().equals(estado))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isAfter(fin))
          .toList();
    }

    model.addAttribute("oportunidades", oportunidades);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("estado", estado);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);

    return "reportes/oportunidades";
  }

  @GetMapping("/reportes/ventas")
  public String reporteVentas(
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      Model model) {

    List<Oportunidad> oportunidades = oportunidadService.listarTodos();

    if (vendedorId != null) {
      oportunidades = oportunidades.stream()
          .filter(o -> o.getVendedor() != null && o.getVendedor().getId().equals(vendedorId))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isAfter(fin))
          .toList();
    }

    BigDecimal totalVentas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    long ventasGanadas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .count();

    long ventasPerdidas = oportunidades.stream()
        .filter(o -> "Perdido".equals(o.getEstado()))
        .count();

    model.addAttribute("oportunidades", oportunidades);
    model.addAttribute("totalVentas", totalVentas);
    model.addAttribute("ventasGanadas", ventasGanadas);
    model.addAttribute("ventasPerdidas", ventasPerdidas);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);

    return "reportes/ventas";
  }

  @GetMapping("/reportes/clientes")
  public String reporteClientes(Model model) {
    List<Cliente> clientes = clienteService.listarTodos();

    long clientesActivos = clientes.stream()
        .filter(c -> "Activo".equals(c.getEstado()))
        .count();

    long clientesInactivos = clientes.stream()
        .filter(c -> "Inactivo".equals(c.getEstado()))
        .count();

    model.addAttribute("clientes", clientes);
    model.addAttribute("clientesActivos", clientesActivos);
    model.addAttribute("clientesInactivos", clientesInactivos);
    model.addAttribute("totalClientes", clientes.size());

    return "reportes/clientes";
  }

  @GetMapping("/reportes/vendedor")
  public String reportePorVendedor(
      @RequestParam Long vendedorId,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      Model model) {
    Vendedor vendedor = vendedorService.buscarPorId(vendedorId);

    List<Oportunidad> oportunidades = oportunidadService.listarTodos().stream()
        .filter(o -> o.getVendedor() != null && o.getVendedor().getId().equals(vendedorId))
        .toList();

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isAfter(fin))
          .toList();
    }

    List<Cliente> clientes = clienteService.listarTodos().stream()
        .filter(c -> c.getVendedor() != null && c.getVendedor().getId().equals(vendedorId))
        .toList();

    BigDecimal totalVentas = oportunidades.stream()
        .filter(o -> "Ganado".equals(o.getEstado()))
        .map(Oportunidad::getMonto)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    model.addAttribute("vendedor", vendedor);
    model.addAttribute("oportunidades", oportunidades);
    model.addAttribute("clientes", clientes);
    model.addAttribute("totalVentas", totalVentas);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);

    return "reportes/vendedor";
  }
}
