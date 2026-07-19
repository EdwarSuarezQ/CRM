package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import com.crm.util.FechaUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    model.addAttribute("oportunidades", oportunidadService.buscar(nombre, estado, vendedorId, inicio, fin));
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
  public String guardarOportunidad(
      @Valid @ModelAttribute Oportunidad oportunidad,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      return "oportunidades/formulario";
    }
    oportunidadService.guardar(oportunidad, oportunidad.getClienteId(), oportunidad.getVendedorId());
    return "redirect:/oportunidades";
  }

  @GetMapping("/oportunidades/editar/{id}")
  public String editarOportunidad(@PathVariable Long id, Model model) {
    model.addAttribute("oportunidad", oportunidadService.buscarPorId(id));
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
    oportunidadService.cerrar(id, resultado);
    return "redirect:/oportunidades";
  }
}
