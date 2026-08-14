package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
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
import com.crm.entity.Prospecto;
import com.crm.util.Paginas;
import com.crm.entity.EstadoProspecto;
import com.crm.repository.EstadoProspectoRepository;
import com.crm.service.ProspectoService;
import com.crm.service.VendedorService;

@Controller
public class ProspectoController {

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoProspectoRepository estadoProspectoRepository;

  @GetMapping("/prospectos")
  public String listarProspectos(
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

    List<Prospecto> prospectos = prospectoService.buscar(nombre, estado, vendedorId, inicio, fin);
    if (estado == null || estado.isBlank()) {
      prospectos = prospectos.stream()
          .filter(p -> p.getEstado() != null && !"Convertido".equals(p.getEstado().getNombre()))
          .toList();
    }
    Pageable pageable = PageRequest.of(page, size);
    Page<Prospecto> pagina = Paginas.paginar(prospectos, pageable);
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
    model.addAttribute("prospectos", pagina);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("filtros", filtros);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosProspecto", estadoProspectoRepository.findAll());
    return "prospectos/listar";
  }

  @GetMapping("/prospectos/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("prospecto", new Prospecto());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosProspecto", estadoProspectoRepository.findAll());
    return "prospectos/formulario";
  }

  @PostMapping("/prospectos/guardar")
  public String guardarProspecto(
      @Valid @ModelAttribute Prospecto prospecto,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("prospecto", prospecto);
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("estadosProspecto", estadoProspectoRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "prospectos/formulario";
    }
    prospectoService.guardar(prospecto, prospecto.getVendedorId());
    redirectAttributes.addFlashAttribute("mensaje", "Prospecto guardado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/editar/{id}")
  public String editarProspecto(@PathVariable Long id, Model model) {
    model.addAttribute("prospecto", prospectoService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosProspecto", estadoProspectoRepository.findAll());
    return "prospectos/formulario";
  }

  @GetMapping("/prospectos/eliminar/{id}")
  public String eliminarProspecto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    prospectoService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Prospecto eliminado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/convertir/{id}")
  public String convertirACliente(@PathVariable Long id) {
    if (prospectoService.buscarPorId(id) != null) {
      return "redirect:/clientes/nuevo?prospectoId=" + id;
    }
    return "redirect:/prospectos";
  }
}


