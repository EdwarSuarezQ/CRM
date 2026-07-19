package com.crm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.crm.service.DashboardService;

@Controller
public class DashboardController {

  @Autowired
  private DashboardService dashboardService;

  @GetMapping("/dashboard")
  public String mostrarDashboard(Model model) {
    DashboardService.MetricasDashboard m = dashboardService.obtenerMetricas();
    model.addAttribute("totalClientes", m.totalClientes());
    model.addAttribute("clientesActivos", m.clientesActivos());
    model.addAttribute("clientesInactivos", m.clientesInactivos());
    model.addAttribute("totalOportunidades", m.totalOportunidades());
    model.addAttribute("oportunidadesNuevas", m.oportunidadesNuevas());
    model.addAttribute("oportunidadesEnNegociacion", m.oportunidadesEnNegociacion());
    model.addAttribute("oportunidadesGanadas", m.oportunidadesGanadas());
    model.addAttribute("oportunidadesPerdidas", m.oportunidadesPerdidas());
    model.addAttribute("totalProspectos", m.totalProspectos());
    model.addAttribute("totalVentas", m.totalVentas());
    model.addAttribute("totalVentasCount", m.totalVentasCount());
    model.addAttribute("valorPipeline", m.valorPipeline());
    model.addAttribute("totalVendedores", m.totalVendedores());
    model.addAttribute("vendedoresActivos", m.vendedoresActivos());
    model.addAttribute("vendedoresInactivos", m.vendedoresInactivos());
    model.addAttribute("tareasPendientes", m.tareasPendientes());
    model.addAttribute("tareasVencidas", m.tareasVencidas());
    return "dashboard/index";
  }
}
