package com.crm.controller;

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
import com.crm.entity.Oportunidad;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.VendedorService;

@Controller
public class OportunidadController {

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/oportunidades")
  public String listarOportunidades(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    List<Oportunidad> oportunidades = oportunidadService.listarTodos();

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

    if (vendedorId != null) {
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
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "oportunidades/listar";
  }

  @GetMapping("/oportunidades/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("oportunidad", new Oportunidad());
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "oportunidades/formulario";
  }

  @PostMapping("/oportunidades/guardar")
  public String guardarOportunidad(@ModelAttribute Oportunidad oportunidad) {
    if (oportunidad.getClienteId() != null) {
      oportunidad.setCliente(clienteService.buscarPorId(oportunidad.getClienteId()));
    } else {
      oportunidad.setCliente(null);
    }
    if (oportunidad.getVendedorId() != null) {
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
    model.addAttribute("oportunidad", oportunidad);
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "oportunidades/formulario";
  }

  @GetMapping("/oportunidades/eliminar/{id}")
  public String eliminarOportunidad(@PathVariable Long id) {
    oportunidadService.eliminar(id);
    return "redirect:/oportunidades";
  }

  @GetMapping("/oportunidades/cerrar/{id}")
  public String cerrarOportunidad(@PathVariable Long id, @RequestParam String resultado) {
    Oportunidad oportunidad = oportunidadService.buscarPorId(id);
    if (oportunidad != null) {
      oportunidad.setEstado(resultado); // "Ganado" o "Perdido"
      // El servicio se encarga de poner la fechaCierre automáticamente
      oportunidadService.guardar(oportunidad);
    }
    return "redirect:/oportunidades";
  }
}
