package com.crm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.repository.EstadoOportunidadRepository;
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

  @Autowired
  private EstadoOportunidadRepository estadoOportunidadRepository;

  @GetMapping("/reportes")
  public String mostrarReportes(
      @RequestParam(required = false) Long opVendedorId,
      @RequestParam(required = false) String opEstado,
      @RequestParam(required = false) String opFechaInicio,
      @RequestParam(required = false) String opFechaFin,
      @RequestParam(required = false) Long venVendedorId,
      @RequestParam(required = false) String venFechaInicio,
      @RequestParam(required = false) String venFechaFin,
      Model model) {

    LocalDate opInicio = FechaUtils.parsear(opFechaInicio);
    LocalDate opFin = FechaUtils.parsear(opFechaFin);
    model.addAttribute("oportunidades", reporteService.datosOportunidades(opVendedorId, opEstado, opInicio, opFin));
    model.addAttribute("opVendedorId", opVendedorId);
    model.addAttribute("opEstado", opEstado);
    model.addAttribute("opFechaInicio", opFechaInicio);
    model.addAttribute("opFechaFin", opFechaFin);

    model.addAttribute("clientes", reporteService.datosClientes());
    model.addAttribute("clientesActivos", reporteService.contarClientesActivos());
    model.addAttribute("clientesInactivos", reporteService.contarClientesInactivos());
    model.addAttribute("totalClientes", reporteService.datosClientes().size());

    model.addAttribute("ventas", reporteService.datosVentasReporte());

    model.addAttribute("venVendedorId", venVendedorId);
    model.addAttribute("venFechaInicio", venFechaInicio);
    model.addAttribute("venFechaFin", venFechaFin);
    if (venVendedorId != null) {
      LocalDate venInicio = FechaUtils.parsear(venFechaInicio);
      LocalDate venFin = FechaUtils.parsear(venFechaFin);
      ReporteService.ResumenVendedor resumen = reporteService.resumenVendedor(venVendedorId, venInicio, venFin);
      model.addAttribute("vendedor", resumen.vendedor());
      model.addAttribute("vOportunidades", resumen.oportunidades());
      model.addAttribute("vClientes", resumen.clientes());
      model.addAttribute("totalVentas", resumen.totalVentas());
    }

    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
    return "reportes/index";
  }

  @GetMapping("/reportes/ventas")
  public String reporteVentas(Model model) {
    model.addAttribute("ventas", reporteService.datosVentasReporte());
    return "reportes/ventas";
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
    model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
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

