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
import com.crm.entity.Oportunidad;
import com.crm.util.Paginas;
import com.crm.entity.EstadoOportunidad;
import com.crm.repository.EstadoOportunidadRepository;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.VendedorService;

@Controller
public class OportunidadController {

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoOportunidadRepository estadoOportunidadRepository;

  @GetMapping("/oportunidades")
  public String listarOportunidades(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    Pageable pageable = PageRequest.of(page, size);
    Page<Oportunidad> oportunidades =
        Paginas.paginar(oportunidadService.buscar(nombre, estado, vendedorId, inicio, fin), pageable);
    Map<String, Object> filtros = new LinkedHashMap<>();
    if (nombre != null && !nombre.isBlank()) {
      filtros.put("nombre", nombre);
    }
    if (estado != null && !estado.isBlank()) {
      filtros.put("estado", estado);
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
    model.addAttribute("oportunidades", oportunidades);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("filtros", filtros);
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
    return "oportunidades/listar";
  }

  @GetMapping("/oportunidades/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("oportunidad", new Oportunidad());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
    return "oportunidades/formulario";
  }

  @PostMapping("/oportunidades/guardar")
  public String guardarOportunidad(
      @Valid @ModelAttribute Oportunidad oportunidad,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("oportunidad", oportunidad);
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "oportunidades/formulario";
    }
    oportunidadService.guardar(oportunidad, oportunidad.getClienteId(), oportunidad.getVendedorId());
    redirectAttributes.addFlashAttribute("mensaje", "Oportunidad guardada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/oportunidades";
  }

  @GetMapping("/oportunidades/editar/{id}")
  public String editarOportunidad(@PathVariable Long id, Model model) {
    model.addAttribute("oportunidad", oportunidadService.buscarPorId(id));
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosOportunidad", estadoOportunidadRepository.findAll());
    return "oportunidades/formulario";
  }

  @GetMapping("/oportunidades/eliminar/{id}")
  public String eliminarOportunidad(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    oportunidadService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Oportunidad eliminada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/oportunidades";
  }

  @GetMapping("/oportunidades/cerrar/{id}")
  public String cerrarOportunidad(@PathVariable Long id, @RequestParam String resultado, RedirectAttributes redirectAttributes) {
    oportunidadService.cerrar(id, resultado);
    if ("Ganado".equals(resultado)) {
      redirectAttributes.addFlashAttribute("mensaje", "Oportunidad marcada como GANADA.");
      redirectAttributes.addFlashAttribute("tituloMensaje", "Oportunidad ganada");
    } else {
      redirectAttributes.addFlashAttribute("mensaje", "Oportunidad marcada como PERDIDA.");
      redirectAttributes.addFlashAttribute("tituloMensaje", "Oportunidad perdida");
    }
    redirectAttributes.addFlashAttribute("tipoMensaje", "Ganado".equals(resultado) ? "success" : "warning");
    return "redirect:/oportunidades";
  }
}
