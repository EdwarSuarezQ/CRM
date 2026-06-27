package com.crm.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Cliente;
import com.crm.entity.Prospecto;
import com.crm.entity.Vendedor;
import com.crm.service.ClienteService;
import com.crm.service.ProspectoService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private UserContextService userContextService;

  @GetMapping({"", "/"})
  public String listarClientes(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      Model model) {

    List<Cliente> clientes = clienteService.listarTodos();
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();

    if (userContextService.esVendedor()) {
      clientes = clientes.stream()
          .filter(c -> vendedorActual != null && c.getVendedor() != null
              && vendedorActual.getId().equals(c.getVendedor().getId()))
          .toList();
    }

    if (nombre != null && !nombre.isBlank()) {
      clientes = clientes.stream()
          .filter(c -> c.getNombre() != null && c.getNombre().toLowerCase().contains(nombre.toLowerCase()))
          .toList();
    }

    if (estado != null && !estado.isBlank()) {
      clientes = clientes.stream()
          .filter(c -> estado.equals(c.getEstado()))
          .toList();
    }

    if (userContextService.puedeVerTodo() && vendedorId != null) {
      clientes = clientes.stream()
          .filter(c -> vendedorId.equals(c.getVendedorId()))
          .toList();
    }

    model.addAttribute("clientes", clientes);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("vendedores", vendedoresPermitidos());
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
      Prospecto prospecto = prospectoService.buscarPorId(prospectoId);
      if (prospecto != null) {
        cliente.setNombre(prospecto.getNombre());
        cliente.setCorreo(prospecto.getCorreo());
        cliente.setTelefono(prospecto.getTelefono());
        cliente.setEmpresa(prospecto.getEmpresa());
        cliente.setVendedorId(prospecto.getVendedorId());
        prospectoService.eliminar(prospectoId);
      }
    } else {
      cliente.setNombre(nombre);
      cliente.setCorreo(correo);
      cliente.setTelefono(telefono);
      cliente.setEmpresa(empresa);
      cliente.setVendedorId(vendedorId);
    }
    if (userContextService.esVendedor() && userContextService.obtenerVendedorActual() != null) {
      cliente.setVendedor(userContextService.obtenerVendedorActual());
    }
    model.addAttribute("cliente", cliente);
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "clientes/formulario";
  }

  @PostMapping("/guardar")
  public String guardarCliente(@ModelAttribute Cliente cliente) {
    if (cliente.getId() != null) {
      Cliente existente = clienteService.buscarPorId(cliente.getId());
      if (existente == null || !puedeGestionarCliente(existente)) {
        return "redirect:/clientes";
      }
    }

    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) {
        return "redirect:/clientes";
      }
      cliente.setVendedor(vendedorActual);
    } else if (cliente.getVendedorId() != null) {
      cliente.setVendedor(vendedorService.buscarPorId(cliente.getVendedorId()));
    } else {
      cliente.setVendedor(null);
    }
    clienteService.guardar(cliente);
    return "redirect:/clientes";
  }

  @GetMapping("/editar/{id}")
  public String editarCliente(@PathVariable Long id, Model model) {
    Cliente cliente = clienteService.buscarPorId(id);
    if (cliente == null || !puedeGestionarCliente(cliente)) {
      return "redirect:/clientes";
    }
    model.addAttribute("cliente", cliente);
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "clientes/formulario";
  }

  @GetMapping("/eliminar/{id}")
  public String eliminarCliente(@PathVariable Long id) {
    Cliente cliente = clienteService.buscarPorId(id);
    if (cliente == null || !puedeGestionarCliente(cliente)) {
      return "redirect:/clientes";
    }
    clienteService.eliminar(id);
    return "redirect:/clientes";
  }

  private List<Vendedor> vendedoresPermitidos() {
    if (!userContextService.esVendedor()) {
      return vendedorService.listarTodos();
    }
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();
    if (vendedorActual == null) {
      return List.of();
    }
    return List.of(vendedorActual);
  }

  private boolean puedeGestionarCliente(Cliente cliente) {
    return userContextService.puedeVerTodo() || userContextService.perteneceAlVendedor(cliente.getVendedor());
  }
}
