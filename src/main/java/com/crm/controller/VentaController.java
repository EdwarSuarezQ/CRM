package com.crm.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.LinkedHashMap;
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
import com.crm.entity.Venta;
import com.crm.util.Paginas;
import com.crm.entity.EstadoVenta;
import com.crm.entity.MetodoPago;
import com.crm.repository.EstadoVentaRepository;
import com.crm.repository.MetodoPagoRepository;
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
  private EstadoVentaRepository estadoVentaRepository;

  @Autowired
  private MetodoPagoRepository metodoPagoRepository;

  @Autowired
  private OportunidadService oportunidadService;

  @GetMapping("/ventas")
  public String listarVentas(
      @RequestParam(required = false) Long clienteId,
      @RequestParam(required = false) Long vendedorId,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String fechaInicio,
      @RequestParam(required = false) String fechaFin,
      @RequestParam(value = "page", required = false, defaultValue = "0") int page,
      @RequestParam(value = "size", required = false, defaultValue = "10") int size,
      Model model) {

    LocalDate inicio = FechaUtils.parsear(fechaInicio);
    LocalDate fin = FechaUtils.parsear(fechaFin);

    Pageable pageable = PageRequest.of(page, size);
    Page<Venta> ventas = Paginas.paginar(ventaService.buscar(clienteId, vendedorId, estado, inicio, fin), pageable);
    Map<String, Object> filtros = new LinkedHashMap<>();
    if (clienteId != null) {
      filtros.put("clienteId", clienteId);
    }
    if (vendedorId != null) {
      filtros.put("vendedorId", vendedorId);
    }
    if (estado != null && !estado.isBlank()) {
      filtros.put("estado", estado);
    }
    if (fechaInicio != null && !fechaInicio.isBlank()) {
      filtros.put("fechaInicio", fechaInicio);
    }
    if (fechaFin != null && !fechaFin.isBlank()) {
      filtros.put("fechaFin", fechaFin);
    }
    model.addAttribute("ventas", ventas);
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("estadosVenta", estadoVentaRepository.findAll());
    model.addAttribute("clienteId", clienteId);
    model.addAttribute("vendedorId", vendedorId);
    model.addAttribute("estado", estado);
    model.addAttribute("fechaInicio", fechaInicio);
    model.addAttribute("fechaFin", fechaFin);
    model.addAttribute("filtros", filtros);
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
    model.addAttribute("estadosVenta", estadoVentaRepository.findAll());
    model.addAttribute("metodosPago", metodoPagoRepository.findAll());
    return "ventas/formulario";
  }

  @PostMapping("/ventas/guardar")
  public String guardarVenta(
      @Valid @ModelAttribute Venta venta,
      BindingResult result,
      Model model,
      RedirectAttributes redirectAttributes) {
    if (result.hasErrors()) {
      model.addAttribute("venta", venta);
      model.addAttribute("clientes", clienteService.listarTodos());
      model.addAttribute("vendedores", vendedorService.listarTodos());
      model.addAttribute("oportunidades", oportunidadService.listarTodos());
      model.addAttribute("estadosVenta", estadoVentaRepository.findAll());
      model.addAttribute("metodosPago", metodoPagoRepository.findAll());
      model.addAttribute("mensaje", "No se pudo guardar. Revisa los campos obligatorios.");
      model.addAttribute("tipoMensaje", "error");
      return "ventas/formulario";
    }
    ventaService.guardar(venta, venta.getClienteId(), venta.getVendedorId(), venta.getOportunidadId());
    redirectAttributes.addFlashAttribute("mensaje", "Venta guardada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Guardado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "success");
    return "redirect:/ventas";
  }

  @GetMapping("/ventas/editar/{id}")
  public String editarVenta(@PathVariable Long id, Model model) {
    model.addAttribute("venta", ventaService.buscarPorId(id));
    model.addAttribute("clientes", clienteService.listarTodos());
    model.addAttribute("vendedores", vendedorService.listarTodos());
    model.addAttribute("oportunidades", oportunidadService.listarTodos());
    model.addAttribute("estadosVenta", estadoVentaRepository.findAll());
    model.addAttribute("metodosPago", metodoPagoRepository.findAll());
    return "ventas/formulario";
  }

  @GetMapping("/ventas/eliminar/{id}")
  public String eliminarVenta(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    ventaService.eliminar(id);
    redirectAttributes.addFlashAttribute("mensaje", "Venta eliminada correctamente.");
    redirectAttributes.addFlashAttribute("tituloMensaje", "Eliminado");
    redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
    return "redirect:/ventas";
  }
}


