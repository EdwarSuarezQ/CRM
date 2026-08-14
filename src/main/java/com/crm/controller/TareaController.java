package com.crm.controller;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Tarea;
import com.crm.entity.EstadoTarea;
import com.crm.entity.PrioridadTarea;
import com.crm.repository.EstadoTareaRepository;
import com.crm.repository.PrioridadTareaRepository;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.TareaService;
import com.crm.service.VendedorService;

@Controller
public class TareaController {

  @Autowired
  private TareaService tareaService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private EstadoTareaRepository estadoTareaRepository;

  @Autowired
  private PrioridadTareaRepository prioridadTareaRepository;


  @GetMapping("/tareas")
  public String listarTareas(
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "prioridad", required = false) String prioridad,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Tarea> tareas = tareaService.buscar(estado, vendedorId, prioridad, pageable);
    Map<String, Object> filtros = new LinkedHashMap<>();
    if (estado != null && !estado.isBlank()) {
      filtros.put("estado", estado);
    }
    if (prioridad != null && !prioridad.isBlank()) {
      filtros.put("prioridad", prioridad);
    }
    if (vendedorId != null) {
      filtros.put("vendedorId", vendedorId);
    }
    model.addAttribute("tareas", tareas);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("prioridad", prioridad);
    model.addAttribute("filtros", filtros);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("estadosTarea", estadoTareaRepository.findAll());
    model.addAttribute("prioridadesTarea", prioridadTareaRepository.findAll());
    return "tareas/listar";
  }

  @GetMapping("/tareas/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("tarea", new Tarea());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("estadosTarea", estadoTareaRepository.findAll());
    model.addAttribute("prioridadesTarea", prioridadTareaRepository.findAll());
    return "tareas/formulario";
  }

  @PostMapping("/tareas/guardar")
  public String guardarTarea(
      @Valid @ModelAttribute Tarea tarea,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("tarea", tarea);
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("oportunidades", oportunidadService.listarTodos());
      model.addAttribute("estadosTarea", estadoTareaRepository.findAll());
      model.addAttribute("prioridadesTarea", prioridadTareaRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "tareas/formulario";
    }
    tareaService.guardar(tarea, tarea.getVendedorId(), tarea.getClienteId(), tarea.getOportunidadId());
    redirectAttributes.addFlashAttribute("mensaje", "Tarea guardada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/tareas";
  }

  @GetMapping("/tareas/editar/{id}")
  public String editarTarea(@PathVariable Long id, Model model) {
    model.addAttribute("tarea", tareaService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("estadosTarea", estadoTareaRepository.findAll());
    model.addAttribute("prioridadesTarea", prioridadTareaRepository.findAll());
    return "tareas/formulario";
  }

  @GetMapping("/tareas/eliminar/{id}")
  public String eliminarTarea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    tareaService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Tarea eliminada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/tareas";
  }

  @GetMapping("/tareas/completar/{id}")
  public String completarTarea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    tareaService.completar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Tarea completada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Tarea completada");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/tareas";
  }

  @GetMapping("/tareas/reabrir/{id}")
  public String reabrirTarea(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    tareaService.reabrir(id);
    redirectAttributes.addFlashAttribute("mensaje", "Tarea reabierta correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Tarea reabierta");
    redirectAttributes.addFlashAttribute("tipoMensaje", "info");
    return "redirect:/tareas";
  }
}

