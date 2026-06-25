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
import com.crm.entity.ActividadComercial;
import com.crm.service.ActividadComercialService;
import com.crm.service.OportunidadService;
import com.crm.service.VendedorService;

@Controller
public class ActividadComercialController {

  @Autowired
  private ActividadComercialService actividadComercialService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/actividades")
  public String listarActividades(
      @RequestParam(value = "tipo", required = false) String tipo,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<ActividadComercial> actividades = actividadComercialService.listarTodos();

    if (tipo != null && !tipo.isBlank()) {
      actividades = actividades.stream()
          .filter(a -> tipo.equals(a.getTipo()))
          .toList();
    }

    if (vendedorId != null) {
      actividades = actividades.stream()
          .filter(a -> vendedorId.equals(a.getVendedorId()))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      LocalDateTime inicioDt = inicio.atStartOfDay();
      actividades = actividades.stream()
          .filter(a -> a.getFecha() != null && !a.getFecha().isBefore(inicioDt))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      LocalDateTime finDt = fin.atTime(LocalTime.MAX);
      actividades = actividades.stream()
          .filter(a -> a.getFecha() != null && !a.getFecha().isAfter(finDt))
          .toList();
    }

    model.addAttribute("actividades", actividades);
    model.addAttribute("tipo", tipo);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "actividades/listar";
  }

  @GetMapping("/actividades/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("actividad", new ActividadComercial());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "actividades/formulario";
  }

  @PostMapping("/actividades/guardar")
  public String guardarActividad(@ModelAttribute ActividadComercial actividad) {
    if (actividad.getOportunidadId() != null) {
      actividad.setOportunidad(oportunidadService.buscarPorId(actividad.getOportunidadId()));
    } else {
      actividad.setOportunidad(null);
    }
    if (actividad.getVendedorId() != null) {
      actividad.setVendedor(vendedorService.buscarPorId(actividad.getVendedorId()));
    } else {
      actividad.setVendedor(null);
    }
    actividadComercialService.guardar(actividad);
    return "redirect:/actividades";
  }

  @GetMapping("/actividades/editar/{id}")
  public String editarActividad(@PathVariable Long id, Model model) {
    ActividadComercial actividad = actividadComercialService.buscarPorId(id);
    model.addAttribute("actividad", actividad);
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "actividades/formulario";
  }

  @GetMapping("/actividades/eliminar/{id}")
  public String eliminarActividad(@PathVariable Long id) {
    actividadComercialService.eliminar(id);
    return "redirect:/actividades";
  }
}
