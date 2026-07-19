package com.crm.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Tarea;
import com.crm.service.TareaService;
import com.crm.service.VendedorService;

@Controller
public class TareaController {

  @Autowired
  private TareaService tareaService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/tareas")
  public String listarTareas(
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "prioridad", required = false) String prioridad,
      Model model) {
    model.addAttribute("tareas", tareaService.buscar(estado, vendedorId, prioridad));
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("prioridad", prioridad);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "tareas/listar";
  }

  @GetMapping("/tareas/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("tarea", new Tarea());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "tareas/formulario";
  }

  @PostMapping("/tareas/guardar")
  public String guardarTarea(
      @Valid @ModelAttribute Tarea tarea,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("vendedores", vendedorService.listarTodos());
      return "tareas/formulario";
    }
    tareaService.guardar(tarea, tarea.getVendedorId());
    return "redirect:/tareas";
  }

  @GetMapping("/tareas/editar/{id}")
  public String editarTarea(@PathVariable Long id, Model model) {
    model.addAttribute("tarea", tareaService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "tareas/formulario";
  }

  @GetMapping("/tareas/eliminar/{id}")
  public String eliminarTarea(@PathVariable Long id) {
    tareaService.eliminar(id);
    return "redirect:/tareas";
  }

  @GetMapping("/tareas/completar/{id}")
  public String completarTarea(@PathVariable Long id) {
    tareaService.completar(id);
    return "redirect:/tareas";
  }
}
