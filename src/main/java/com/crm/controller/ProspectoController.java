package com.crm.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Prospecto;
import com.crm.entity.Vendedor;
import com.crm.service.ProspectoService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;

@Controller
public class ProspectoController {

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private UserContextService userContextService;

  @GetMapping("/prospectos")
  public String listarProspectos(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<Prospecto> prospectos = prospectoService.listarTodos();
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();

    if (userContextService.esVendedor()) {
      prospectos = prospectos.stream()
          .filter(p -> vendedorActual != null && p.getVendedor() != null
              && vendedorActual.getId().equals(p.getVendedor().getId()))
          .toList();
    }

    if (nombre != null && !nombre.isBlank()) {
      prospectos = prospectos.stream()
          .filter(p -> p.getNombre() != null && p.getNombre().toLowerCase().contains(nombre.toLowerCase()))
          .toList();
    }

    if (estado != null && !estado.isBlank()) {
      prospectos = prospectos.stream()
          .filter(p -> estado.equals(p.getEstado()))
          .toList();
    }

    if (userContextService.puedeVerTodo() && vendedorId != null) {
      prospectos = prospectos.stream()
          .filter(p -> vendedorId.equals(p.getVendedorId()))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      LocalDateTime inicioDt = inicio.atStartOfDay();
      prospectos = prospectos.stream()
          .filter(p -> p.getFechaContacto() != null && !p.getFechaContacto().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      LocalDateTime finDt = fin.atTime(LocalTime.MAX);
      prospectos = prospectos.stream()
          .filter(p -> p.getFechaContacto() != null && !p.getFechaContacto().isAfter(fin))
          .toList();
    }

    model.addAttribute("prospectos", prospectos);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "prospectos/listar";
  }

  @GetMapping("/prospectos/nuevo")
  public String mostrarFormulario(Model model) {
    Prospecto prospecto = new Prospecto();
    if (userContextService.esVendedor() && userContextService.obtenerVendedorActual() != null) {
      prospecto.setVendedor(userContextService.obtenerVendedorActual());
    }
    model.addAttribute("prospecto", prospecto);
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "prospectos/formulario";
  }

  @PostMapping("/prospectos/guardar")
  public String guardarProspecto(@ModelAttribute Prospecto prospecto) {
    if (prospecto.getId() != null) {
      Prospecto existente = prospectoService.buscarPorId(prospecto.getId());
      if (existente == null || !puedeGestionarProspecto(existente)) {
        return "redirect:/prospectos";
      }
    }

    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) {
        return "redirect:/prospectos";
      }
      prospecto.setVendedor(vendedorActual);
    } else if (prospecto.getVendedorId() != null) {
      prospecto.setVendedor(vendedorService.buscarPorId(prospecto.getVendedorId()));
    } else {
      prospecto.setVendedor(null);
    }
    prospectoService.guardar(prospecto);
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/editar/{id}")
  public String editarProspecto(@PathVariable Long id, Model model) {
    Prospecto prospecto = prospectoService.buscarPorId(id);
    if (prospecto == null || !puedeGestionarProspecto(prospecto)) {
      return "redirect:/prospectos";
    }
    model.addAttribute("prospecto", prospecto);
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "prospectos/formulario";
  }

  @GetMapping("/prospectos/eliminar/{id}")
  public String eliminarProspecto(@PathVariable Long id) {
    Prospecto prospecto = prospectoService.buscarPorId(id);
    if (prospecto == null || !puedeGestionarProspecto(prospecto)) {
      return "redirect:/prospectos";
    }
    prospectoService.eliminar(id);
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/convertir/{id}")
  public String convertirACliente(@PathVariable Long id) {
    Prospecto prospecto = prospectoService.buscarPorId(id);
    if (prospecto != null && puedeGestionarProspecto(prospecto)) {
      return "redirect:/nuevo?prospectoId=" + id;
    }
    return "redirect:/prospectos";
  }

  private List<Vendedor> vendedoresPermitidos() {
    if (!userContextService.esVendedor()) {
      return vendedorService.listarTodos();
    }
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();
    if (vendedorActual == null) {
      return List.of();
    }
    return List.of(vendedorActual);
  }

  private boolean puedeGestionarProspecto(Prospecto prospecto) {
    return userContextService.puedeVerTodo() || userContextService.perteneceAlVendedor(prospecto.getVendedor());
  }
}
