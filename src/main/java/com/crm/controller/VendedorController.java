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
import com.crm.entity.Vendedor;
import com.crm.util.Paginas;
import com.crm.entity.EstadoVendedor;
import com.crm.repository.EstadoVendedorRepository;
import com.crm.service.VendedorService;

@Controller
public class VendedorController {

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoVendedorRepository estadoVendedorRepository;

  @GetMapping("/vendedores")
  public String listarVendedores(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Vendedor> vendedores = Paginas.paginar(vendedorService.buscar(nombre, estado), pageable);
    Map<String, Object> filtros = new LinkedHashMap<>();
    if (nombre != null && !nombre.isBlank()) {
      filtros.put("nombre", nombre);
    }
    if (estado != null && !estado.isBlank()) {
      filtros.put("estado", estado);
    }
    model.addAttribute("vendedores", vendedores);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("filtros", filtros);
    model.addAttribute("estadosVendedor", estadoVendedorRepository.findAll());
    return "vendedores/listar";
  }

  @GetMapping("/vendedores/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("vendedor", new Vendedor());
    model.addAttribute("estadosVendedor", estadoVendedorRepository.findAll());
    return "vendedores/formulario";
  }

  @PostMapping("/vendedores/guardar")
  public String guardarVendedor(
      @Valid @ModelAttribute Vendedor vendedor,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("vendedor", vendedor);
      model.addAttribute("estadosVendedor", estadoVendedorRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "vendedores/formulario";
    }
    vendedorService.guardar(vendedor);
    redirectAttributes.addFlashAttribute("mensaje", "Vendedor guardado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/vendedores";
  }

  @GetMapping("/vendedores/editar/{id}")
  public String editarVendedor(@PathVariable Long id, Model model) {
    model.addAttribute("vendedor", vendedorService.buscarPorId(id));
    model.addAttribute("estadosVendedor", estadoVendedorRepository.findAll());
    return "vendedores/formulario";
  }

  @GetMapping("/vendedores/eliminar/{id}")
  public String eliminarVendedor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    vendedorService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Vendedor eliminado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/vendedores";
  }
}


