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
import com.crm.entity.Oportunidad;
import com.crm.entity.Vendedor;
import com.crm.service.ActividadComercialService;
import com.crm.service.OportunidadService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;

@Controller
public class ActividadComercialController {

  @Autowired
  private ActividadComercialService actividadComercialService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private UserContextService userContextService;

  @GetMapping("/actividades")
  public String listarActividades(
      @RequestParam(value = "tipo", required = false) String tipo,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<ActividadComercial> actividades = actividadComercialService.listarTodos();
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();

    if (userContextService.esVendedor()) {
      actividades = actividades.stream()
          .filter(a -> vendedorActual != null && a.getVendedor() != null
              && vendedorActual.getId().equals(a.getVendedor().getId()))
          .toList();
    }

    if (tipo != null && !tipo.isBlank()) {
      actividades = actividades.stream()
          .filter(a -> tipo.equals(a.getTipo()))
          .toList();
    }

    if (userContextService.puedeVerTodo() && vendedorId != null) {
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
    model.addAttribute("oportunidades", oportunidadesPermitidas());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "actividades/listar";
  }

  @GetMapping("/actividades/nuevo")
  public String mostrarFormulario(Model model) {
    ActividadComercial actividad = new ActividadComercial();
    if (userContextService.esVendedor() && userContextService.obtenerVendedorActual() != null) {
      actividad.setVendedor(userContextService.obtenerVendedorActual());
    }
    model.addAttribute("actividad", actividad);
    model.addAttribute("oportunidades", oportunidadesPermitidas());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "actividades/formulario";
  }

  @PostMapping("/actividades/guardar")
  public String guardarActividad(@ModelAttribute ActividadComercial actividad) {
    if (actividad.getId() != null) {
      ActividadComercial existente = actividadComercialService.buscarPorId(actividad.getId());
      if (existente == null || !puedeGestionarActividad(existente)) {
        return "redirect:/actividades";
      }
    }

    if (actividad.getOportunidadId() != null) {
      Oportunidad oportunidad = oportunidadService.buscarPorId(actividad.getOportunidadId());
      if (oportunidad == null) {
        return "redirect:/actividades";
      }
      if (userContextService.esVendedor() && !userContextService.perteneceAlVendedor(oportunidad.getVendedor())) {
        return "redirect:/actividades";
      }
      actividad.setOportunidad(oportunidad);
    } else {
      actividad.setOportunidad(null);
    }

    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) {
        return "redirect:/actividades";
      }
      actividad.setVendedor(vendedorActual);
    } else if (actividad.getVendedorId() != null) {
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
    if (actividad == null || !puedeGestionarActividad(actividad)) {
      return "redirect:/actividades";
    }
    model.addAttribute("actividad", actividad);
    model.addAttribute("oportunidades", oportunidadesPermitidas());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "actividades/formulario";
  }

  @GetMapping("/actividades/eliminar/{id}")
  public String eliminarActividad(@PathVariable Long id) {
    ActividadComercial actividad = actividadComercialService.buscarPorId(id);
    if (actividad == null || !puedeGestionarActividad(actividad)) {
      return "redirect:/actividades";
    }
    actividadComercialService.eliminar(id);
    return "redirect:/actividades";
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

  private List<Oportunidad> oportunidadesPermitidas() {
    List<Oportunidad> oportunidades = oportunidadService.listarTodos();
    if (!userContextService.esVendedor()) {
      return oportunidades;
    }

    Vendedor vendedorActual = userContextService.obtenerVendedorActual();
    if (vendedorActual == null) {
      return List.of();
    }

    return oportunidades.stream()
        .filter(o -> o.getVendedor() != null && vendedorActual.getId().equals(o.getVendedor().getId()))
        .toList();
  }

  private boolean puedeGestionarActividad(ActividadComercial actividad) {
    return userContextService.puedeVerTodo() || userContextService.perteneceAlVendedor(actividad.getVendedor());
  }
}
