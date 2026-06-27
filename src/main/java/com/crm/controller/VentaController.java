package com.crm.controller;

import com.crm.entity.Cliente;
import com.crm.entity.Oportunidad;
import com.crm.entity.Vendedor;
import com.crm.entity.Venta;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.UserContextService;
import com.crm.service.VendedorService;
import com.crm.service.VentaService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

  @Autowired
  private UserContextService userContextService;

  // ========================================================
  //  LISTADO PRINCIPAL  (vista diferenciada por rol)
  // ========================================================
  @GetMapping("/ventas")
  public String listarVentas(
      @RequestParam(value = "cliente",     required = false) String clienteFiltro,
      @RequestParam(value = "estado",      required = false) String estado,
      @RequestParam(value = "vendedorId",  required = false) Long vendedorId,
      @RequestParam(value = "fechaInicio", required = false) String fechaInicio,
      @RequestParam(value = "fechaFin",    required = false) String fechaFin,
      Model model) {

    boolean esVendedor     = userContextService.esVendedor();
    boolean puedeVerTodo   = userContextService.puedeVerTodo();
    Vendedor vendedorActual = userContextService.obtenerVendedorActual();

    // --- Base de ventas según rol ---
    List<Venta> ventas = obtenerVentasBase(esVendedor, vendedorActual);

    // --- Filtros ---
    if (clienteFiltro != null && !clienteFiltro.isBlank()) {
      ventas = ventas.stream()
          .filter(v -> v.getCliente() != null
              && v.getCliente().getNombre() != null
              && v.getCliente().getNombre().toLowerCase().contains(clienteFiltro.toLowerCase()))
          .toList();
    }

    if (estado != null && !estado.isBlank()) {
      ventas = ventas.stream()
          .filter(v -> estado.equals(v.getEstado()))
          .toList();
    }

    if (puedeVerTodo && vendedorId != null) {
      ventas = ventas.stream()
          .filter(v -> v.getVendedor() != null && vendedorId.equals(v.getVendedor().getId()))
          .toList();
    }

    if (fechaInicio != null && !fechaInicio.isBlank()) {
      LocalDate inicio = LocalDate.parse(fechaInicio);
      ventas = ventas.stream()
          .filter(v -> v.getFechaVenta() != null && !v.getFechaVenta().isBefore(inicio))
          .toList();
    }

    if (fechaFin != null && !fechaFin.isBlank()) {
      LocalDate fin = LocalDate.parse(fechaFin);
      ventas = ventas.stream()
          .filter(v -> v.getFechaVenta() != null && !v.getFechaVenta().isAfter(fin))
          .toList();
    }

    // --- KPIs de la lista filtrada ---
    BigDecimal totalVentas = ventas.stream()
        .filter(v -> !"Anulada".equals(v.getEstado()))
        .map(Venta::getMonto)
        .filter(Objects::nonNull)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    long ventasRegistradas = ventas.stream().filter(v -> "Registrada".equals(v.getEstado())).count();
    long ventasFacturadas  = ventas.stream().filter(v -> "Facturada".equals(v.getEstado())).count();
    long ventasAnuladas    = ventas.stream().filter(v -> "Anulada".equals(v.getEstado())).count();

    // --- KPIs globales (de BD, no filtrados) ---
    if (esVendedor && vendedorActual != null) {
      Long vid = vendedorActual.getId();
      model.addAttribute("kpiTotal",       ventaService.sumMontoTotalByVendedor(vid));
      model.addAttribute("kpiFacturado",   ventaService.sumMontoFacturadoByVendedor(vid));
      model.addAttribute("kpiRegistradas", ventaService.contarPorVendedorYEstado(vid, "Registrada"));
      model.addAttribute("kpiFacturadas",  ventaService.contarPorVendedorYEstado(vid, "Facturada"));
      model.addAttribute("kpiAnuladas",    ventaService.contarPorVendedorYEstado(vid, "Anulada"));
      model.addAttribute("ventasRecientes", ventaService.listarRecientesPorVendedor(vid));
    } else {
      model.addAttribute("kpiTotal",       ventaService.sumMontoTotal());
      model.addAttribute("kpiFacturado",   ventaService.sumMontoFacturado());
      model.addAttribute("kpiRegistradas", ventaService.contarPorEstado("Registrada"));
      model.addAttribute("kpiFacturadas",  ventaService.contarPorEstado("Facturada"));
      model.addAttribute("kpiAnuladas",    ventaService.contarPorEstado("Anulada"));
      model.addAttribute("ventasRecientes", ventaService.listarRecientes());
    }

    model.addAttribute("ventas",          ventas);
    model.addAttribute("totalVentas",     totalVentas);
    model.addAttribute("ventasRegistradas", ventasRegistradas);
    model.addAttribute("ventasFacturadas",  ventasFacturadas);
    model.addAttribute("ventasAnuladas",    ventasAnuladas);
    model.addAttribute("clienteFiltro",   clienteFiltro);
    model.addAttribute("estado",          estado);
    model.addAttribute("vendedorId",      vendedorId);
    model.addAttribute("fechaInicio",     fechaInicio);
    model.addAttribute("fechaFin",        fechaFin);
    model.addAttribute("vendedores",      vendedoresPermitidos());
    model.addAttribute("tituloVentas",    esVendedor ? "Mis Ventas" : "Gestión de Ventas");

    // Decidir qué vista renderizar
    return esVendedor ? "ventas/listar-vendedor" : "ventas/listar-admin";
  }

  // ========================================================
  //  DETALLE DE UNA VENTA
  // ========================================================
  @GetMapping("/ventas/detalle/{id}")
  public String verDetalle(@PathVariable Long id, Model model) {
    Venta venta = ventaService.buscarPorId(id);
    if (venta == null || !puedeGestionarVenta(venta)) {
      return "redirect:/ventas";
    }
    model.addAttribute("venta", venta);
    return "ventas/detalle";
  }

  // ========================================================
  //  FORMULARIO NUEVO / EDITAR
  // ========================================================
  @GetMapping("/ventas/nuevo")
  public String mostrarFormulario(Model model) {
    Venta venta = new Venta();
    venta.setFechaVenta(LocalDate.now());
    venta.setEstado("Registrada");

    Vendedor vendedorActual = userContextService.obtenerVendedorActual();
    if (userContextService.esVendedor() && vendedorActual != null) {
      venta.setVendedor(vendedorActual);
    }

    prepararFormulario(model, venta);
    return "ventas/formulario";
  }

  @GetMapping("/ventas/editar/{id}")
  public String editarVenta(@PathVariable Long id, Model model) {
    Venta venta = ventaService.buscarPorId(id);
    if (venta == null || !puedeGestionarVenta(venta)) {
      return "redirect:/ventas";
    }
    prepararFormulario(model, venta);
    return "ventas/formulario";
  }

  // ========================================================
  //  GUARDAR
  // ========================================================
  @PostMapping("/ventas/guardar")
  public String guardarVenta(@ModelAttribute Venta venta) {
    Venta ventaExistente = null;
    if (venta.getId() != null) {
      ventaExistente = ventaService.buscarPorId(venta.getId());
      if (ventaExistente == null || !puedeGestionarVenta(ventaExistente)) {
        return "redirect:/ventas";
      }
    }

    Oportunidad oportunidad = null;
    if (venta.getOportunidadId() != null) {
      oportunidad = oportunidadService.buscarPorId(venta.getOportunidadId());
      if (oportunidad == null) return "redirect:/ventas";
      if (userContextService.esVendedor()
          && !userContextService.perteneceAlVendedor(oportunidad.getVendedor())) {
        return "redirect:/ventas";
      }
      venta.setOportunidad(oportunidad);
    }

    if (venta.getClienteId() != null) {
      Cliente cliente = clienteService.buscarPorId(venta.getClienteId());
      if (cliente == null) return "redirect:/ventas";
      if (userContextService.esVendedor()
          && !userContextService.perteneceAlVendedor(cliente.getVendedor())) {
        return "redirect:/ventas";
      }
      venta.setCliente(cliente);
    } else if (oportunidad != null && oportunidad.getCliente() != null) {
      venta.setCliente(oportunidad.getCliente());
    }

    if (userContextService.esVendedor()) {
      Vendedor vendedorActual = userContextService.obtenerVendedorActual();
      if (vendedorActual == null) return "redirect:/ventas";
      venta.setVendedor(vendedorActual);
    } else if (venta.getVendedorId() != null) {
      venta.setVendedor(vendedorService.buscarPorId(venta.getVendedorId()));
    } else if (oportunidad != null && oportunidad.getVendedor() != null) {
      venta.setVendedor(oportunidad.getVendedor());
    }

    if (venta.getMonto() == null && oportunidad != null) {
      venta.setMonto(oportunidad.getMonto());
    }

    if (venta.getFechaVenta() == null) {
      venta.setFechaVenta(LocalDate.now());
    }

    if (venta.getEstado() == null || venta.getEstado().isBlank()) {
      venta.setEstado("Registrada");
    }

    if (venta.getCodigo() == null || venta.getCodigo().isBlank()) {
      if (ventaExistente != null
          && ventaExistente.getCodigo() != null
          && !ventaExistente.getCodigo().isBlank()) {
        venta.setCodigo(ventaExistente.getCodigo());
      } else {
        venta.setCodigo("VNT-" + System.currentTimeMillis());
      }
    }

    Venta ventaGuardada = ventaService.guardar(venta);

    if ("Facturada".equals(ventaGuardada.getEstado()) && ventaGuardada.getOportunidad() != null) {
      Oportunidad op = ventaGuardada.getOportunidad();
      op.setEstado("Ganado");
      op.setFechaCierre(ventaGuardada.getFechaVenta());
      oportunidadService.guardar(op);
    }

    return "redirect:/ventas";
  }

  // ========================================================
  //  ELIMINAR  (solo ADMIN / GERENTE)
  // ========================================================
  @GetMapping("/ventas/eliminar/{id}")
  public String eliminarVenta(@PathVariable Long id) {
    if (!userContextService.puedeVerTodo()) {
      return "redirect:/ventas";
    }
    ventaService.eliminar(id);
    return "redirect:/ventas";
  }

  // ========================================================
  //  HELPERS PRIVADOS
  // ========================================================
  private void prepararFormulario(Model model, Venta venta) {
    model.addAttribute("venta",          venta);
    model.addAttribute("clientes",       clientesPermitidos());
    model.addAttribute("vendedores",     vendedoresPermitidos());
    model.addAttribute("oportunidades",  oportunidadesPermitidas());
    model.addAttribute("tituloFormulario",
        venta.getId() == null ? "Nueva Venta" : "Editar Venta #" + venta.getCodigo());
  }

  private List<Venta> obtenerVentasBase(boolean esVendedor, Vendedor vendedorActual) {
    if (esVendedor) {
      if (vendedorActual == null) return List.of();
      return ventaService.listarPorVendedor(vendedorActual.getId());
    }
    return ventaService.listarTodos();
  }

  private List<Cliente> clientesPermitidos() {
    List<Cliente> clientes = clienteService.listarTodos();
    if (!userContextService.esVendedor()) return clientes;

    Vendedor v = userContextService.obtenerVendedorActual();
    if (v == null) return List.of();
    return clientes.stream()
        .filter(c -> c.getVendedor() != null && v.getId().equals(c.getVendedor().getId()))
        .toList();
  }

  private List<Vendedor> vendedoresPermitidos() {
    if (!userContextService.esVendedor()) return vendedorService.listarTodos();
    Vendedor v = userContextService.obtenerVendedorActual();
    return v == null ? List.of() : List.of(v);
  }

  private List<Oportunidad> oportunidadesPermitidas() {
    List<Oportunidad> ops = oportunidadService.listarTodos();
    if (!userContextService.esVendedor()) return ops;

    Vendedor v = userContextService.obtenerVendedorActual();
    if (v == null) return List.of();
    return ops.stream()
        .filter(o -> o.getVendedor() != null && v.getId().equals(o.getVendedor().getId()))
        .toList();
  }

  private boolean puedeGestionarVenta(Venta venta) {
    return userContextService.puedeVerTodo()
        || userContextService.perteneceAlVendedor(venta.getVendedor());
  }
}
