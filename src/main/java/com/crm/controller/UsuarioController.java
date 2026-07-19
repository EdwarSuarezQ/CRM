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
import com.crm.entity.Usuario;
import com.crm.service.RolService;
import com.crm.service.UsuarioService;

@Controller
public class UsuarioController {

  @Autowired
  private UsuarioService usuarioService;

  @Autowired
  private RolService rolService;

  @GetMapping("/usuarios")
  public String listarUsuarios(Model model) {
    model.addAttribute("usuarios", usuarioService.listarTodos());
    model.addAttribute("roles", rolService.listarTodos());
    return "usuarios/listar";
  }

  @GetMapping("/usuarios/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("usuario", new Usuario());
    model.addAttribute("roles", rolService.listarTodos());
    return "usuarios/formulario";
  }

  @PostMapping("/usuarios/guardar")
  public String guardarUsuario(
      @Valid @ModelAttribute Usuario usuario,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("roles", rolService.listarTodos());
      return "usuarios/formulario";
    }
    usuarioService.guardar(usuario, usuario.getRolId());
    return "redirect:/usuarios";
  }

  @GetMapping("/usuarios/editar/{id}")
  public String editarUsuario(@PathVariable Long id, Model model) {
    model.addAttribute("usuario", usuarioService.buscarPorId(id));
    model.addAttribute("roles", rolService.listarTodos());
    return "usuarios/formulario";
  }

  @GetMapping("/usuarios/eliminar/{id}")
  public String eliminarUsuario(@PathVariable Long id) {
    usuarioService.eliminar(id);
    return "redirect:/usuarios";
  }
}
