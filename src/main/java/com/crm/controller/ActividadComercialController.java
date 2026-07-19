package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import com.crm.util.FechaUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    model.addAttribute("actividades", actividadComercialService.buscar(tipo, vendedorId, inicio, fin));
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
  public String guardarActividad(
      @Valid @ModelAttribute ActividadComercial actividad,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("oportunidades", oportunidadService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      return "actividades/formulario";
    }
    actividadComercialService.guardar(actividad, actividad.getOportunidadId(), actividad.getVendedorId());
    return "redirect:/actividades";
  }

  @GetMapping("/actividades/editar/{id}")
  public String editarActividad(@PathVariable Long id, Model model) {
    model.addAttribute("actividad", actividadComercialService.buscarPorId(id));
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
