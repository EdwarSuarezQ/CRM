package com.crm.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import com.crm.entity.Usuario;
import com.crm.service.RolService;
import com.crm.service.UsuarioService;
import com.crm.service.VendedorService;

@Controller
public class UsuarioController {

  @Autowired
  private UsuarioService usuarioService;

  @Autowired
  private RolService rolService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/usuarios")
  public String listarUsuarios(Model model) {
    List<Usuario> usuarios = usuarioService.listarTodos();
    model.addAttribute("usuarios", usuarios);
    model.addAttribute("roles", rolService.listarTodos());
    return "usuarios/listar";
  }

  @GetMapping("/usuarios/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("usuario", new Usuario());
    model.addAttribute("roles", rolService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "usuarios/formulario";
  }

  @PostMapping("/usuarios/guardar")
  public String guardarUsuario(@ModelAttribute Usuario usuario) {
    if (usuario.getVendedorId() != null) {
      usuario.setVendedor(vendedorService.buscarPorId(usuario.getVendedorId()));
    } else {
      usuario.setVendedor(null);
    }
    
    if (usuario.getRolId() != null) {
      usuario.setRol(rolService.buscarPorId(usuario.getRolId()));
    } else {
      usuario.setRol(null);
    }

    usuarioService.guardar(usuario);
    return "redirect:/usuarios";
  }

  @GetMapping("/usuarios/editar/{id}")
  public String editarUsuario(@PathVariable Long id, Model model) {
    Usuario usuario = usuarioService.buscarPorId(id);
    model.addAttribute("usuario", usuario);
    model.addAttribute("roles", rolService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "usuarios/formulario";
  }

  @GetMapping("/usuarios/eliminar/{id}")
  public String eliminarUsuario(@PathVariable Long id) {
    usuarioService.eliminar(id);
    return "redirect:/usuarios";
  }
}
