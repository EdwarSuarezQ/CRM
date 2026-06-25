package com.crm.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.crm.entity.Rol;
import com.crm.service.RolService;

@Controller
public class RolController {

  @Autowired
  private RolService rolService;

  @GetMapping("/roles")
  public String listarRoles(Model model) {
    List<Rol> roles = rolService.listarTodos();
    model.addAttribute("roles", roles);
    return "roles/listar";
  }

  @GetMapping("/roles/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("rol", new Rol());
    return "roles/formulario";
  }

  @PostMapping("/roles/guardar")
  public String guardarRol(@ModelAttribute Rol rol) {
    rolService.guardar(rol);
    return "redirect:/roles";
  }

  @GetMapping("/roles/editar/{id}")
  public String editarRol(@PathVariable Long id, Model model) {
    Rol rol = rolService.buscarPorId(id);
    model.addAttribute("rol", rol);
    return "roles/formulario";
  }

  @GetMapping("/roles/eliminar/{id}")
  public String eliminarRol(@PathVariable Long id) {
    rolService.eliminar(id);
    return "redirect:/roles";
  }
}
