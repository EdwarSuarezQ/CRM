package com.crm.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Cliente;
import com.crm.service.ClienteService;
import com.crm.service.ProspectoService;
import com.crm.service.VendedorService;

@Controller
public class ClienteController {

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private ProspectoService prospectoService;

  @GetMapping({"/", "/clientes"})
  public String listarClientes(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      Model model) {

    model.addAttribute("clientes", clienteService.buscar(nombre, estado, vendedorId));
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "clientes/listar";
  }

  @GetMapping("/nuevo")
  public String mostrarFormulario(
      @RequestParam(value = "prospectoId", required = false) Long prospectoId,
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "correo", required = false) String correo,
      @RequestParam(value = "telefono", required = false) String telefono,
      @RequestParam(value = "empresa", required = false) String empresa,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      Model model) {
    Cliente cliente = new Cliente();
    if (prospectoId != null) {
      var prospecto = prospectoService.buscarPorId(prospectoId);
      if (prospecto != null) {
        cliente.setNombre(prospecto.getNombre());
        cliente.setCorreo(prospecto.getCorreo());
        cliente.setTelefono(prospecto.getTelefono());
        cliente.setEmpresa(prospecto.getEmpresa());
        cliente.setVendedorId(prospecto.getVendedorId());
        model.addAttribute("prospectoOrigenId", prospectoId);
      }
    } else {
      cliente.setNombre(nombre);
      cliente.setCorreo(correo);
      cliente.setTelefono(telefono);
      cliente.setEmpresa(empresa);
      cliente.setVendedorId(vendedorId);
    }
    model.addAttribute("cliente", cliente);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "clientes/formulario";
  }

  @PostMapping("/guardar")
  public String guardarCliente(
      @Valid @ModelAttribute Cliente cliente,
      BindingResult result,
      @RequestParam(value = "prospectoOrigenId", required = false) Long prospectoOrigenId,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("vendedores", vendedorService.listarTodos());
      return "clientes/formulario";
    }
    clienteService.guardarConvertido(cliente, cliente.getVendedorId(), prospectoOrigenId, prospectoService);
    return "redirect:/clientes";
  }

  @GetMapping("/editar/{id}")
  public String editarCliente(@PathVariable Long id, Model model) {
    model.addAttribute("cliente", clienteService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "clientes/formulario";
  }

  @GetMapping("/eliminar/{id}")
  public String eliminarCliente(@PathVariable Long id) {
    clienteService.eliminar(id);
    return "redirect:/clientes";
  }
}
