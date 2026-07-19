package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.crm.entity.Venta;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.VentaService;
import com.crm.service.VendedorService;
import com.crm.util.FechaUtils;

@Controller
public class VentaController {

  @Autowired
  private VentaService ventaService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private OportunidadService oportunidadService;

  @GetMapping("/ventas")
  public String listarVentas(
      @RequestParam(required = false) Long clienteId,
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      Model model) {

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    model.addAttribute("ventas", ventaService.buscar(clienteId, vendedorId, estado, inicio, fin));
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("clienteId", clienteId);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("estado", estado);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    return "ventas/listar";
  }

  @GetMapping("/ventas/nuevo")
  public String mostrarFormulario(
      @RequestParam(required = false) Long oportunidadId,
      Model model) {
    Venta venta = new Venta();
    if (oportunidadId != null) {
      var op = oportunidadService.buscarPorId(oportunidadId);
      if (op != null) {
        venta.setMonto(op.getMonto());
        venta.setCliente(op.getCliente());
        venta.setVendedor(op.getVendedor());
        venta.setOportunidadId(oportunidadId);
        if (op.getCliente() != null) venta.setClienteId(op.getCliente().getId());
        if (op.getVendedor() != null) venta.setVendedorId(op.getVendedor().getId());
      }
    }
    model.addAttribute("venta", venta);
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    return "ventas/formulario";
  }

  @PostMapping("/ventas/guardar")
  public String guardarVenta(
      @Valid @ModelAttribute Venta venta,
      BindingResult result,
      Model model) {
    if (result.hasErrors()) {
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("oportunidades", oportunidadService.listarTodos());
      return "ventas/formulario";
    }
    ventaService.guardar(venta, venta.getClienteId(), venta.getVendedorId(), venta.getOportunidadId());
    return "redirect:/ventas";
  }

  @GetMapping("/ventas/editar/{id}")
  public String editarVenta(@PathVariable Long id, Model model) {
    model.addAttribute("venta", ventaService.buscarPorId(id));
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    return "ventas/formulario";
  }

  @GetMapping("/ventas/eliminar/{id}")
  public String eliminarVenta(@PathVariable Long id) {
    ventaService.eliminar(id);
    return "redirect:/ventas";
  }
}
