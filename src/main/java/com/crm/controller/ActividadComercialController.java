package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import com.crm.util.FechaUtils;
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
import com.crm.entity.ActividadComercial;
import com.crm.util.Paginas;
import com.crm.entity.TipoActividad;
import com.crm.repository.TipoActividadRepository;
import com.crm.service.ActividadComercialService;
import com.crm.service.ClienteService;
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

  @Autowired
  private TipoActividadRepository tipoActividadRepository;

  @Autowired
  private ClienteService clienteService;

  @GetMapping("/actividades")
  public String listarActividades(
      @RequestParam(value = "tipo", required = false) String tipo,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    Pageable pageable = PageRequest.of(page, size);
    Page<ActividadComercial> actividades =
        Paginas.paginar(actividadComercialService.buscar(tipo, vendedorId, inicio, fin), pageable);
    Map<String, Object> filtros = new LinkedHashMap<>();
    if (tipo != null && !tipo.isBlank()) {
      filtros.put("tipo", tipo);
    }
    if (vendedorId != null) {
      filtros.put("vendedorId", vendedorId);
    }
    if (fechaInicio != null && !fechaInicio.isBlank()) {
      filtros.put("fechaInicio", fechaInicio);
    }
    if (fechaFin != null && !fechaFin.isBlank()) {
      filtros.put("fechaFin", fechaFin);
    }
    model.addAttribute("actividades", actividades);
    model.addAttribute("tipo", tipo);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("filtros", filtros);
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("tiposActividad", tipoActividadRepository.findAll());
    return "actividades/listar";
  }

  @GetMapping("/actividades/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("actividad", new ActividadComercial());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("tiposActividad", tipoActividadRepository.findAll());
    return "actividades/formulario";
  }

  @PostMapping("/actividades/guardar")
  public String guardarActividad(
      @Valid @ModelAttribute ActividadComercial actividad,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("actividad", actividad);
      model.addAttribute("oportunidades", oportunidadService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("tiposActividad", tipoActividadRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "actividades/formulario";
    }
    actividadComercialService.guardar(actividad, actividad.getOportunidadId(),
        actividad.getVendedorId(), actividad.getClienteId());
    redirectAttributes.addFlashAttribute("mensaje", "Actividad guardada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/actividades";
  }

  @GetMapping("/actividades/editar/{id}")
  public String editarActividad(@PathVariable Long id, Model model) {
    model.addAttribute("actividad", actividadComercialService.buscarPorId(id));
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("tiposActividad", tipoActividadRepository.findAll());
    return "actividades/formulario";
  }

  @GetMapping("/actividades/eliminar/{id}")
  public String eliminarActividad(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    actividadComercialService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Actividad eliminada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/actividades";
  }
}


