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
import com.crm.entity.Prospecto;
import com.crm.service.ProspectoService;
import com.crm.service.VendedorService;

@Controller
public class ProspectoController {

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private VendedorService vendedorService;

  @GetMapping("/prospectos")
  public String listarProspectos(
      @RequestParam(value = "nombre", required = false) String nombre,
      @RequestParam(value = "estado", required = false) String estado,
      @RequestParam(value = "vendedorId", required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin", required = false) String fechaFin,
      Model model) {

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    model.addAttribute("prospectos", prospectoService.buscar(nombre, estado, vendedorId, inicio, fin));
    model.addAttribute("nombre", nombre);
    model.addAttribute("estado", estado);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/listar";
  }

  @GetMapping("/prospectos/nuevo")
  public String mostrarFormulario(Model model) {
    model.addAttribute("prospecto", new Prospecto());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/formulario";
  }

  @PostMapping("/prospectos/guardar")
  public String guardarProspecto(
      @Valid @ModelAttribute Prospecto prospecto,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("vendedores", vendedorService.listarTodos());
      return "prospectos/formulario";
    }
    prospectoService.guardar(prospecto, prospecto.getVendedorId());
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/editar/{id}")
  public String editarProspecto(@PathVariable Long id, Model model) {
    model.addAttribute("prospecto", prospectoService.buscarPorId(id));
    model.addAttribute("vendedores", vendedorService.listarTodos());
    return "prospectos/formulario";
  }

  @GetMapping("/prospectos/eliminar/{id}")
  public String eliminarProspecto(@PathVariable Long id) {
    prospectoService.eliminar(id);
    return "redirect:/prospectos";
  }

  @GetMapping("/prospectos/convertir/{id}")
  public String convertirACliente(@PathVariable Long id) {
    if (prospectoService.buscarPorId(id) != null) {
      return "redirect:/nuevo?prospectoId=" + id;
    }
    return "redirect:/prospectos";
  }
}
