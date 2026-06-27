package com.crm.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Vendedor;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;

@Controller
public class OportunidadController {

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private UserContextService userContextService;

  @GetMapping("/oportunidades")
  public String listarOportunidades(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<Oportunidad> oportunidades = oportunidadService.listarTodos();
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();

    if (userContextService.esVendedor()) {
      oportunidades = oportunidades.stream()
          .filter(o -> vendedorActual != null && o.getVendedor() != null
              && vendedorActual.getId().equals(o.getVendedor().getId()))
          .toList();
    }

    if (nombre != null && !nombre.isBlank()) {
      oportunidades = oportunidades.stream()
          .filter(o -> o.getNombre() != null && o.getNombre().toLowerCase().contains(nombre.toLowerCase()))
          .toList();
    }

    if (estado != null && !estado.isBlank()) {
      oportunidades = oportunidades.stream()
          .filter(o -> estado.equals(o.getEstado()))
          .toList();
    }

    if (userContextService.puedeVerTodo() && vendedorId != null) {
      oportunidades = oportunidades.stream()
          .filter(o -> vendedorId.equals(o.getVendedorId()))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      oportunidades = oportunidades.stream()
          .filter(o -> o.getFechaCreacion() != null && !o.getFechaCreacion().isAfter(fin))
          .toList();
    }

    model.addAttribute("oportunidades", oportunidades);
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("clientes", clientesPermitidos());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "oportunidades/listar";
  }

  @GetMapping("/oportunidades/nuevo")
  public String mostrarFormulario(Model model) {
    Oportunidad oportunidad = new Oportunidad();
    if (userContextService.esVendedor() && userContextService.obtenerVendedorActual() != null) {
      oportunidad.setVendedor(userContextService.obtenerVendedorActual());
    }
    model.addAttribute("oportunidad", oportunidad);
    model.addAttribute("clientes", clientesPermitidos());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "oportunidades/formulario";
  }

  @PostMapping("/oportunidades/guardar")
  public String guardarOportunidad(@ModelAttribute Oportunidad oportunidad) {
    if (oportunidad.getId() != null) {
      Oportunidad existente = oportunidadService.buscarPorId(oportunidad.getId());
      if (existente == null || !puedeGestionarOportunidad(existente)) {
        return "redirect:/oportunidades";
      }
    }

    if (oportunidad.getClienteId() != null) {
      Cliente cliente = clienteService.buscarPorId(oportunidad.getClienteId());
      if (cliente == null) {
        return "redirect:/oportunidades";
      }
      if (userContextService.esVendedor() && !userContextService.perteneceAlVendedor(cliente.getVendedor())) {
        return "redirect:/oportunidades";
      }
      oportunidad.setCliente(cliente);
    } else {
      oportunidad.setCliente(null);
    }
    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) {
        return "redirect:/oportunidades";
      }
      oportunidad.setVendedor(vendedorActual);
    } else if (oportunidad.getVendedorId() != null) {
      oportunidad.setVendedor(vendedorService.buscarPorId(oportunidad.getVendedorId()));
    } else {
      oportunidad.setVendedor(null);
    }
    oportunidadService.guardar(oportunidad);
    return "redirect:/oportunidades";
  }

  @GetMapping("/oportunidades/editar/{id}")
  public String editarOportunidad(@PathVariable Long id, Model model) {
    Oportunidad oportunidad = oportunidadService.buscarPorId(id);
    if (oportunidad == null || !puedeGestionarOportunidad(oportunidad)) {
      return "redirect:/oportunidades";
    }
    model.addAttribute("oportunidad", oportunidad);
    model.addAttribute("clientes", clientesPermitidos());
    model.addAttribute("vendedores", vendedoresPermitidos());
    return "oportunidades/formulario";
  }

  @GetMapping("/oportunidades/eliminar/{id}")
  public String eliminarOportunidad(@PathVariable Long id) {
    Oportunidad oportunidad = oportunidadService.buscarPorId(id);
    if (oportunidad == null || !puedeGestionarOportunidad(oportunidad)) {
      return "redirect:/oportunidades";
    }
    oportunidadService.eliminar(id);
    return "redirect:/oportunidades";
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

  private List<Cliente> clientesPermitidos() {
    List<Cliente> clientes = clienteService.listarTodos();
    if (!userContextService.esVendedor()) {
      return clientes;
    }

    Vendedor vendedorActual = userContextService.obtenerVendedorActual();
    if (vendedorActual == null) {
      return List.of();
    }

    return clientes.stream()
        .filter(c -> c.getVendedor() != null && vendedorActual.getId().equals(c.getVendedor().getId()))
        .toList();
  }

  private boolean puedeGestionarOportunidad(Oportunidad oportunidad) {
    return userContextService.puedeVerTodo() || userContextService.perteneceAlVendedor(oportunidad.getVendedor());
  }
}
