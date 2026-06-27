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
import com.crm.service.ProspectoService;
import com.crm.service.VendedorService;

@Controller
public class ProspectoController {

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/prospectos")
  public String listarProspectos(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<Prospecto> prospectos = prospectoService.listarTodos();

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

    if (vendedorId != null) {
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
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/listar";
  }

  @GetMapping("/prospectos/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("prospecto", new Prospecto());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/formulario";
  }

  @PostMapping("/prospectos/guardar")
  public String guardarProspecto(@ModelAttribute Prospecto prospecto) {
    if (prospecto.getVendedorId() != null) {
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
    model.addAttribute("prospecto", prospecto);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/formulario";
  }

  @GetMapping("/prospectos/eliminar/{id}")
  public String eliminarProspecto(@PathVariable Long id) {
    prospectoService.eliminar(id);
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/convertir/{id}")
  public String convertirACliente(@PathVariable Long id) {
    Prospecto prospecto = prospectoService.buscarPorId(id);
    if (prospecto != null) {
      // No eliminar aquí — el prospecto se elimina solo si el usuario guarda el cliente
      return "redirect:/nuevo?prospectoId=" + id;
    }
    return "redirect:/prospectos";
  }
}
