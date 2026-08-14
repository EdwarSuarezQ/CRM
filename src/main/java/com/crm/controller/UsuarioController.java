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
import com.crm.entity.Usuario;
import com.crm.util.Paginas;
import com.crm.service.RolService;
import com.crm.service.UsuarioService;

@Controller
public class UsuarioController {

  @Autowired
  private UsuarioService usuarioService;

  @Autowired
  private RolService rolService;

  @GetMapping("/usuarios")
  public String listarUsuarios(
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {
    Pageable pageable = PageRequest.of(page, size);
    Page<Usuario> usuarios = Paginas.paginar(usuarioService.listarTodos(), pageable);
    model.addAttribute("usuarios", usuarios);
    model.addAttribute("filtros", new LinkedHashMap<String, Object>());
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
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("usuario", usuario);
      model.addAttribute("roles", rolService.listarTodos());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "usuarios/formulario";
    }
    usuarioService.guardar(usuario, usuario.getRolId());
    redirectAttributes.addFlashAttribute("mensaje", "Usuario guardado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/usuarios";
  }

  @GetMapping("/usuarios/editar/{id}")
  public String editarUsuario(@PathVariable Long id, Model model) {
    model.addAttribute("usuario", usuarioService.buscarPorId(id));
    model.addAttribute("roles", rolService.listarTodos());
    return "usuarios/formulario";
  }

  @GetMapping("/usuarios/eliminar/{id}")
  public String eliminarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    usuarioService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Usuario eliminado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/usuarios";
  }
}
