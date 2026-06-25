package com.crm.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Vendedor;
import com.crm.service.VendedorService;

@Controller
public class VendedorController {

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/vendedores")
  public String listarVendedores(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      Model model) {
    List<Vendedor> vendedores = vendedorService.listarTodos();

    if (nombre != null && !nombre.isBlank()) {
      vendedores = vendedores.stream()
          .filter(v -> v.getNombre() != null && v.getNombre().toLowerCase().contains(nombre.toLowerCase()))
          .toList();
    }

    if (estado != null && !estado.isBlank()) {
      vendedores = vendedores.stream()
          .filter(v -> estado.equals(v.getEstado()))
          .toList();
    }

    model.addAttribute("vendedores", vendedores);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    return "vendedores/listar";
  }

  @GetMapping("/vendedores/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("vendedor", new Vendedor());
    return "vendedores/formulario";
  }

  @PostMapping("/vendedores/guardar")
  public String guardarVendedor(@ModelAttribute Vendedor vendedor) {
    vendedorService.guardar(vendedor);
    return "redirect:/vendedores";
  }

  @GetMapping("/vendedores/editar/{id}")
  public String editarVendedor(@PathVariable Long id, Model model) {
    Vendedor vendedor = vendedorService.buscarPorId(id);
    model.addAttribute("vendedor", vendedor);
    return "vendedores/formulario";
  }

  @GetMapping("/vendedores/eliminar/{id}")
  public String eliminarVendedor(@PathVariable Long id) {
    vendedorService.eliminar(id);
    return "redirect:/vendedores";
  }
}
