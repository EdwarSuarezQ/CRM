package com.crm.controller;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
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
import com.crm.entity.Cliente;
import com.crm.util.Paginas;
import com.crm.entity.EstadoCliente;
import com.crm.repository.EstadoClienteRepository;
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
  private EstadoClienteRepository estadoClienteRepository;

  @Autowired
  private ProspectoService prospectoService;

  @GetMapping({"/clientes", "/"})
  public String listarClientes(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {

    Pageable pageable = PageRequest.of(page, size);
    Page<Cliente> clientes = Paginas.paginar(clienteService.buscar(nombre, estado, vendedorId), pageable);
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
    model.addAttribute("clientes", clientes);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("filtros", filtros);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosCliente", estadoClienteRepository.findAll());
    return "clientes/listar";
  }

  @GetMapping("/clientes/nuevo")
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
        cliente.setInteres(prospecto.getInteres());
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
    model.addAttribute("estadosCliente", estadoClienteRepository.findAll());
    return "clientes/formulario";
  }

  @PostMapping("/clientes/guardar")
  public String guardarCliente(
      @Valid @ModelAttribute Cliente cliente,
      BindingResult result,
      @RequestParam(value = "prospectoOrigenId", required = false) Long prospectoOrigenId,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("cliente", cliente);
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("estadosCliente", estadoClienteRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "clientes/formulario";
    }
    clienteService.guardarConvertido(cliente, cliente.getVendedorId(), prospectoOrigenId, prospectoService);
    redirectAttributes.addFlashAttribute("mensaje", "Cliente guardado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/clientes";
  }

  @GetMapping("/clientes/editar/{id}")
  public String editarCliente(@PathVariable Long id, Model model) {
    model.addAttribute("cliente", clienteService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosCliente", estadoClienteRepository.findAll());
    return "clientes/formulario";
  }

  @GetMapping("/clientes/eliminar/{id}")
  public String eliminarCliente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    clienteService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Cliente eliminado correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/clientes";
  }
}


