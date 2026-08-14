package com.crm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.crm.entity.Usuario;
import com.crm.service.DashboardService;
import com.crm.service.UsuarioService;
import java.text.NumberFormat;
import java.util.Locale;

@Controller
public class DashboardController {

  @Autowired
  private DashboardService dashboardService;

  @Autowired
  private UsuarioService usuarioService;

  @GetMapping("/dashboard")
  public String mostrarDashboard(Model model) {
    Long vendedorId = null;
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getName() != null) {
      Usuario usuario = usuarioService.buscarPorUsername(auth.getName());
      if (usuario != null && usuario.getVendedor() != null) {
        vendedorId = usuario.getVendedor().getId();
      }
    }
    DashboardService.MetricasDashboard m = dashboardService.obtenerMetricas(vendedorId);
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
    NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "CO"));
    model.addAttribute("totalVentasStr", nf.format(m.totalVentas()));
    model.addAttribute("valorPipelineStr", nf.format(m.valorPipeline()));
    model.addAttribute("totalVendedores", m.totalVendedores());
    model.addAttribute("vendedoresActivos", m.vendedoresActivos());
    model.addAttribute("vendedoresInactivos", m.vendedoresInactivos());
    model.addAttribute("tareasPendientes", m.tareasPendientes());
    model.addAttribute("tareasVencidas", m.tareasVencidas());
    return "dashboard/index";
  }
}
