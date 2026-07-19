package com.crm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.service.ReporteService;
import com.crm.service.VendedorService;
import com.crm.util.FechaUtils;
import java.time.LocalDate;

@Controller
public class ReporteController {

  @Autowired
  private ReporteService reporteService;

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

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    model.addAttribute("oportunidades", reporteService.datosOportunidades(vendedorId, estado, inicio, fin));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("estado", estado);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    return "reportes/oportunidades";
  }

  @GetMapping("/reportes/clientes")
  public String reporteClientes(Model model) {
    model.addAttribute("clientes", reporteService.datosClientes());
    model.addAttribute("clientesActivos", reporteService.contarClientesActivos());
    model.addAttribute("clientesInactivos", reporteService.contarClientesInactivos());
    model.addAttribute("totalClientes", reporteService.datosClientes().size());
    return "reportes/clientes";
  }

  @GetMapping("/reportes/vendedor")
  public String reportePorVendedor(
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      Model model) {
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    if (vendedorId == null) {
      return "reportes/vendedor";
    }
    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);
    ReporteService.ResumenVendedor resumen = reporteService.resumenVendedor(vendedorId, inicio, fin);

    model.addAttribute("vendedor", resumen.vendedor());
    model.addAttribute("oportunidades", resumen.oportunidades());
    model.addAttribute("clientes", resumen.clientes());
    model.addAttribute("totalVentas", resumen.totalVentas());
    return "reportes/vendedor";
  }
}
