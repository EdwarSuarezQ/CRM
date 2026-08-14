package com.crm.controller;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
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
import com.crm.entity.Rol;
import com.crm.util.Paginas;
import com.crm.service.RolService;

@Controller
public class RolController {

  @Autowired
  private RolService rolService;

  @GetMapping("/roles")
  public String listarRoles(
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Rol> roles = Paginas.paginar(rolService.listarTodos(), pageable);
    model.addAttribute("roles", roles);
    model.addAttribute("filtros", new LinkedHashMap<String, Object>());
    return "roles/listar";
  }

  @GetMapping("/roles/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("rol", new Rol());
    return "roles/formulario";
  }

  @PostMapping("/roles/guardar")
  public String guardarRol(
      @Valid @ModelAttribute Rol rol,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("rol", rol);
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "roles/formulario";
    }
    rolService.guardar(rol);
    redirectAttributes.addFlashAttribute("mensaje", "Rol guardado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/roles";
  }

  @GetMapping("/roles/editar/{id}")
  public String editarRol(@PathVariable Long id, Model model) {
    model.addAttribute("rol", rolService.buscarPorId(id));
    return "roles/formulario";
  }

  @GetMapping("/roles/eliminar/{id}")
  public String eliminarRol(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    rolService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Rol eliminado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/roles";
  }
}
