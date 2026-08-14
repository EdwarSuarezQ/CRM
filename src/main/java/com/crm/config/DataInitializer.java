package com.crm.config;

import com.crm.entity.ActividadComercial;
import com.crm.entity.Cliente;
import com.crm.entity.EstadoCliente;
import com.crm.entity.EstadoOportunidad;
import com.crm.entity.EstadoProspecto;
import com.crm.entity.EstadoTarea;
import com.crm.entity.EstadoVendedor;
import com.crm.entity.EstadoVenta;
import com.crm.entity.MetodoPago;
import com.crm.entity.Oportunidad;
import com.crm.entity.PrioridadTarea;
import com.crm.entity.Prospecto;
import com.crm.entity.Rol;
import com.crm.entity.Tarea;
import com.crm.entity.TipoActividad;
import com.crm.entity.Usuario;
import com.crm.entity.Vendedor;
import com.crm.entity.Venta;
import com.crm.repository.EstadoClienteRepository;
import com.crm.repository.EstadoOportunidadRepository;
import com.crm.repository.EstadoProspectoRepository;
import com.crm.repository.EstadoTareaRepository;
import com.crm.repository.EstadoVendedorRepository;
import com.crm.repository.EstadoVentaRepository;
import com.crm.repository.MetodoPagoRepository;
import com.crm.repository.PrioridadTareaRepository;
import com.crm.repository.TipoActividadRepository;
import com.crm.service.ActividadComercialService;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.ProspectoService;
import com.crm.service.RolService;
import com.crm.service.TareaService;
import com.crm.service.UsuarioService;
import com.crm.service.VendedorService;
import com.crm.service.VentaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

  private EstadoCliente estadoCliente(EstadoClienteRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoCliente(nombre, color)));
  }

  private EstadoVendedor estadoVendedor(EstadoVendedorRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoVendedor(nombre, color)));
  }

  private EstadoOportunidad estadoOportunidad(EstadoOportunidadRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoOportunidad(nombre, color)));
  }

  private EstadoProspecto estadoProspecto(EstadoProspectoRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoProspecto(nombre, color)));
  }

  private EstadoVenta estadoVenta(EstadoVentaRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoVenta(nombre, color)));
  }

  private EstadoTarea estadoTarea(EstadoTareaRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new EstadoTarea(nombre, color)));
  }

  private TipoActividad tipoActividad(TipoActividadRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new TipoActividad(nombre, color)));
  }

  private PrioridadTarea prioridadTarea(PrioridadTareaRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new PrioridadTarea(nombre, color)));
  }

  private MetodoPago metodoPago(MetodoPagoRepository repo, String nombre, String color) {
    return repo.findByNombre(nombre).orElseGet(() -> repo.save(new MetodoPago(nombre, color)));
  }

  @Bean
  CommandLineRunner init(
      RolService rolService,
      UsuarioService usuarioService,
      VendedorService vendedorService,
      ClienteService clienteService,
      ProspectoService prospectoService,
      OportunidadService oportunidadService,
      ActividadComercialService actividadService,
      TareaService tareaService,
      VentaService ventaService,
      EstadoClienteRepository estadoClienteRepository,
      EstadoVendedorRepository estadoVendedorRepository,
      EstadoOportunidadRepository estadoOportunidadRepository,
      EstadoProspectoRepository estadoProspectoRepository,
      EstadoVentaRepository estadoVentaRepository,
      EstadoTareaRepository estadoTareaRepository,
      TipoActividadRepository tipoActividadRepository,
      PrioridadTareaRepository prioridadTareaRepository,
      MetodoPagoRepository metodoPagoRepository) {
    return args -> {

      if (rolService.listarTodos().isEmpty()) {
        Rol admin = new Rol();
        admin.setNombre("ADMIN");
        rolService.guardar(admin);

        Rol vendedor = new Rol();
        vendedor.setNombre("VENDEDOR");
        rolService.guardar(vendedor);

        Rol gerente = new Rol();
        gerente.setNombre("GERENTE");
        rolService.guardar(gerente);

        Usuario user = new Usuario();
        user.setUsername("admin");
        user.setPassword("admin");
        user.setRol(admin);
        usuarioService.guardar(user);

        Usuario user2 = new Usuario();
        user2.setUsername("vendedor");
        user2.setPassword("vendedor");
        user2.setRol(vendedor);
        user2.setVendedor(vendedorService.buscarPorId(2L));
        usuarioService.guardar(user2);

        Usuario user3 = new Usuario();
        user3.setUsername("gerente");
        user3.setPassword("gerente");
        user3.setRol(gerente);
        usuarioService.guardar(user3);
      }

      if (vendedorService.listarTodos().isEmpty()) {
        Vendedor v1 = new Vendedor();
        v1.setNombre("Ana Martínez");
        v1.setCorreo("ana.martinez@empresa.com");
        v1.setTelefono("3001112233");
        v1.setEstado(estadoVendedor(estadoVendedorRepository, "Activo", "bg-green-100 text-green-700"));
        vendedorService.guardar(v1);

        Vendedor v2 = new Vendedor();
        v2.setNombre("Carlos Ruiz");
        v2.setCorreo("carlos.ruiz@empresa.com");
        v2.setTelefono("3004445566");
        v2.setEstado(estadoVendedor(estadoVendedorRepository, "Activo", "bg-green-100 text-green-700"));
        vendedorService.guardar(v2);

        Vendedor v3 = new Vendedor();
        v3.setNombre("Lucía Gómez");
        v3.setCorreo("lucia.gomez@empresa.com");
        v3.setTelefono("3007778899");
        v3.setEstado(estadoVendedor(estadoVendedorRepository, "Inactivo", "bg-red-100 text-red-700"));
        vendedorService.guardar(v3);
      }

      Usuario usuarioVendedor = usuarioService.buscarPorUsername("vendedor");
      if (usuarioVendedor != null) {
        usuarioService.enlazarVendedor(usuarioVendedor, vendedorService.buscarPorId(2L));
      }

      if (clienteService.listarTodos().isEmpty()) {
        Vendedor v1 = vendedorService.buscarPorId(1L);
        Vendedor v2 = vendedorService.buscarPorId(2L);

        Cliente c1 = new Cliente();
        c1.setNombre("Constructora del Pacífico");
        c1.setCorreo("compras@constructora.com");
        c1.setTelefono("6012223344");
        c1.setEmpresa("Constructora del Pacífico S.A.");
        c1.setEstado(estadoCliente(estadoClienteRepository, "Activo", "bg-green-100 text-green-700"));
        c1.setVendedor(v1);
        clienteService.guardar(c1);

        Cliente c2 = new Cliente();
        c2.setNombre("Tecnologías Andinas");
        c2.setCorreo("info@tecnologiasandinas.co");
        c2.setTelefono("6015556677");
        c2.setEmpresa("Andinas Tech Ltda.");
        c2.setEstado(estadoCliente(estadoClienteRepository, "Activo", "bg-green-100 text-green-700"));
        c2.setVendedor(v2);
        clienteService.guardar(c2);

        Cliente c3 = new Cliente();
        c3.setNombre("Distribuidora Buenavista");
        c3.setCorreo("ventas@buenavista.com");
        c3.setTelefono("6028889900");
        c3.setEmpresa("Buenavista S.A.S.");
        c3.setEstado(estadoCliente(estadoClienteRepository, "Inactivo", "bg-red-100 text-red-700"));
        c3.setVendedor(v1);
        clienteService.guardar(c3);

        Cliente c4 = new Cliente();
        c4.setNombre("Industrias Marinas");
        c4.setCorreo("contacto@industriasmarias.co");
        c4.setTelefono("6031234567");
        c4.setEmpresa("Industrias Marinas S.A.");
        c4.setEstado(estadoCliente(estadoClienteRepository, "Activo", "bg-green-100 text-green-700"));
        c4.setVendedor(v2);
        clienteService.guardar(c4);
      }

      if (prospectoService.listarTodos().isEmpty()) {
        Vendedor v1 = vendedorService.buscarPorId(1L);
        Vendedor v2 = vendedorService.buscarPorId(2L);

        Prospecto p1 = new Prospecto();
        p1.setNombre("Soluciones Integrales S.A.");
        p1.setCorreo("prospecto1@soluciones.com");
        p1.setTelefono("6043332211");
        p1.setEmpresa("Soluciones Integrales");
        p1.setInteres("Software de ventas");
        p1.setEstado(estadoProspecto(estadoProspectoRepository, "Nuevo", "bg-blue-100 text-blue-700"));
        p1.setFechaContacto(LocalDate.now().minusDays(5));
        p1.setVendedor(v1);
        prospectoService.guardar(p1);

        Prospecto p2 = new Prospecto();
        p2.setNombre("Agropecuaria El Sol");
        p2.setCorreo("info@agroelsol.com");
        p2.setTelefono("6054443322");
        p2.setEmpresa("Agropecuaria El Sol");
        p2.setInteres("Equipos tecnológicos");
        p2.setEstado(estadoProspecto(estadoProspectoRepository, "Contactado", "bg-purple-100 text-purple-700"));
        p2.setFechaContacto(LocalDate.now().minusDays(10));
        p2.setVendedor(v2);
        prospectoService.guardar(p2);

        Prospecto p3 = new Prospecto();
        p3.setNombre("Logística Costa Verde");
        p3.setCorreo("contacto@costaverde.co");
        p3.setTelefono("6065554433");
        p3.setEmpresa("Costa Verde Ltda.");
        p3.setInteres("Gestión de clientes");
        p3.setEstado(estadoProspecto(estadoProspectoRepository, "En negociación", "bg-amber-100 text-amber-700"));
        p3.setFechaContacto(LocalDate.now().minusDays(2));
        p3.setVendedor(v1);
        prospectoService.guardar(p3);
      }

      if (oportunidadService.listarTodos().isEmpty()) {
        Vendedor v1 = vendedorService.buscarPorId(1L);
        Vendedor v2 = vendedorService.buscarPorId(2L);
        Cliente c1 = clienteService.buscarPorId(1L);
        Cliente c2 = clienteService.buscarPorId(2L);
        Cliente c4 = clienteService.buscarPorId(4L);

        Oportunidad o1 = new Oportunidad();
        o1.setNombre("Implementación CRM - Constructora");
        o1.setDescripcion("Licencia anual de 50 usuarios");
        o1.setMonto(new BigDecimal("12000000"));
        o1.setEstado(estadoOportunidad(estadoOportunidadRepository, "En negociación", "bg-amber-100 text-amber-700"));
        o1.setFechaCreacion(LocalDate.now().minusDays(15));
        o1.setFechaCierre(LocalDate.now().plusDays(15));
        o1.setCliente(c1);
        o1.setVendedor(v1);
        oportunidadService.guardar(o1);

        Oportunidad o2 = new Oportunidad();
        o2.setNombre("Módulo de inventario - Andinas");
        o2.setDescripcion("Ampliación del sistema actual");
        o2.setMonto(new BigDecimal("8000000"));
        o2.setEstado(estadoOportunidad(estadoOportunidadRepository, "Contactado", "bg-purple-100 text-purple-700"));
        o2.setFechaCreacion(LocalDate.now().minusDays(8));
        o2.setFechaCierre(LocalDate.now().plusDays(22));
        o2.setCliente(c2);
        o2.setVendedor(v2);
        oportunidadService.guardar(o2);

        Oportunidad o3 = new Oportunidad();
        o3.setNombre("Renovación soporte - Marinas");
        o3.setDescripcion("Contrato de soporte anual");
        o3.setMonto(new BigDecimal("4500000"));
        o3.setEstado(estadoOportunidad(estadoOportunidadRepository, "Ganado", "bg-green-100 text-green-700"));
        o3.setFechaCreacion(LocalDate.now().minusDays(30));
        o3.setFechaCierre(LocalDate.now().minusDays(5));
        o3.setCliente(c4);
        o3.setVendedor(v2);
        oportunidadService.guardar(o3);

        Oportunidad o4 = new Oportunidad();
        o4.setNombre("Consultoría inicial - Buenavista");
        o4.setDescripcion("Diagnóstico de procesos comerciales");
        o4.setMonto(new BigDecimal("2500000"));
        o4.setEstado(estadoOportunidad(estadoOportunidadRepository, "Perdido", "bg-red-100 text-red-700"));
        o4.setFechaCreacion(LocalDate.now().minusDays(40));
        o4.setFechaCierre(LocalDate.now().minusDays(12));
        o4.setCliente(clienteService.buscarPorId(3L));
        o4.setVendedor(v1);
        oportunidadService.guardar(o4);

        Oportunidad o5 = new Oportunidad();
        o5.setNombre("Capacitación equipo ventas - Constructora");
        o5.setDescripcion("Taller de uso del CRM");
        o5.setMonto(new BigDecimal("1800000"));
        o5.setEstado(estadoOportunidad(estadoOportunidadRepository, "Nuevo", "bg-blue-100 text-blue-700"));
        o5.setFechaCreacion(LocalDate.now().minusDays(3));
        o5.setFechaCierre(LocalDate.now().plusDays(20));
        o5.setCliente(c1);
        o5.setVendedor(v1);
        oportunidadService.guardar(o5);
      }

      if (actividadService.listarTodos().isEmpty()) {
        Vendedor v1 = vendedorService.buscarPorId(1L);
        Vendedor v2 = vendedorService.buscarPorId(2L);
        Oportunidad o1 = oportunidadService.buscarPorId(1L);
        Oportunidad o2 = oportunidadService.buscarPorId(2L);

        ActividadComercial a1 = new ActividadComercial();
        a1.setTipo(tipoActividad(tipoActividadRepository, "Llamada", "background-color:#dbeafe;color:#1d4ed8"));
        a1.setDescripcion("Llamada de seguimiento con decisor");
        a1.setFecha(LocalDateTime.now().minusDays(4));
        a1.setResultado("Interesado en propuesta");
        a1.setOportunidad(o1);
        a1.setVendedor(v1);
        actividadService.guardar(a1);

        ActividadComercial a2 = new ActividadComercial();
        a2.setTipo(tipoActividad(tipoActividadRepository, "Visita", "background-color:#ede9fe;color:#6d28d9"));
        a2.setDescripcion("Visita técnica a instalaciones del cliente");
        a2.setFecha(LocalDateTime.now().minusDays(2));
        a2.setResultado("Reunión positiva");
        a2.setOportunidad(o2);
        a2.setVendedor(v2);
        actividadService.guardar(a2);

        ActividadComercial a3 = new ActividadComercial();
        a3.setTipo(tipoActividad(tipoActividadRepository, "Correo", "background-color:#ffedd5;color:#c2410c"));
        a3.setDescripcion("Envío de cotización formal");
        a3.setFecha(LocalDateTime.now().minusDays(1));
        a3.setResultado("Cotización entregada");
        a3.setOportunidad(o1);
        a3.setVendedor(v1);
        actividadService.guardar(a3);
      }

      estadoTarea(estadoTareaRepository, "Completada", "bg-green-100 text-green-700");

      if (tareaService.listarTodos().isEmpty()) {
        Vendedor v1 = vendedorService.buscarPorId(1L);
        Vendedor v2 = vendedorService.buscarPorId(2L);

        Tarea t1 = new Tarea();
        t1.setTitulo("Enviar contrato firmado");
        t1.setDescripcion("Enviar contrato a Constructora del Pacífico");
        t1.setFechaVencimiento(LocalDate.now().plusDays(3));
        t1.setEstado(estadoTarea(estadoTareaRepository, "Pendiente", "bg-yellow-100 text-yellow-700"));
        t1.setPrioridad(prioridadTarea(prioridadTareaRepository, "Alta", "bg-red-100 text-red-700"));
        t1.setVendedor(v1);
        tareaService.guardar(t1);

        Tarea t2 = new Tarea();
        t2.setTitulo("Agendar demo de inventario");
        t2.setDescripcion("Coordinar demo con Andinas Tech");
        t2.setFechaVencimiento(LocalDate.now().plusDays(7));
        t2.setEstado(estadoTarea(estadoTareaRepository, "Pendiente", "bg-yellow-100 text-yellow-700"));
        t2.setPrioridad(prioridadTarea(prioridadTareaRepository, "Media", "bg-amber-100 text-amber-700"));
        t2.setVendedor(v2);
        tareaService.guardar(t2);

        Tarea t3 = new Tarea();
        t3.setTitulo("Seguimiento post-venta Marinas");
        t3.setDescripcion("Llamar para validar satisfacción");
        t3.setFechaVencimiento(LocalDate.now().minusDays(1));
        t3.setEstado(estadoTarea(estadoTareaRepository, "Vencida", "bg-red-100 text-red-700"));
        t3.setPrioridad(prioridadTarea(prioridadTareaRepository, "Baja", "bg-green-100 text-green-700"));
        t3.setVendedor(v2);
        tareaService.guardar(t3);
      }

      if (ventaService.listarTodos().isEmpty()) {
        Vendedor v2 = vendedorService.buscarPorId(2L);
        Cliente c4 = clienteService.buscarPorId(4L);
        Oportunidad o3 = oportunidadService.buscarPorId(3L);

        Venta ve1 = new Venta();
        ve1.setMonto(new BigDecimal("4500000"));
        ve1.setFecha(LocalDate.now().minusDays(5));
        ve1.setMetodoPago(metodoPago(metodoPagoRepository, "Transferencia", "bg-blue-100 text-blue-700"));
        ve1.setEstado(estadoVenta(estadoVentaRepository, "Pagada", "bg-green-100 text-green-700"));
        ve1.setNumeroFactura("FAC-0001");
        ve1.setCliente(c4);
        ve1.setVendedor(v2);
        ve1.setOportunidad(o3);
        ventaService.guardar(ve1);

        Venta ve2 = new Venta();
        ve2.setMonto(new BigDecimal("3200000"));
        ve2.setFecha(LocalDate.now().minusDays(2));
        ve2.setMetodoPago(metodoPago(metodoPagoRepository, "Tarjeta", "bg-purple-100 text-purple-700"));
        ve2.setEstado(estadoVenta(estadoVentaRepository, "Pagada", "bg-green-100 text-green-700"));
        ve2.setNumeroFactura("FAC-0002");
        ve2.setCliente(clienteService.buscarPorId(2L));
        ve2.setVendedor(vendedorService.buscarPorId(2L));
        ve2.setOportunidad(null);
        ventaService.guardar(ve2);

        Venta ve3 = new Venta();
        ve3.setMonto(new BigDecimal("1500000"));
        ve3.setFecha(LocalDate.now().plusDays(1));
        ve3.setMetodoPago(metodoPago(metodoPagoRepository, "Efectivo", "bg-green-100 text-green-700"));
        ve3.setEstado(estadoVenta(estadoVentaRepository, "Pendiente", "bg-yellow-100 text-yellow-700"));
        ve3.setNumeroFactura("FAC-0003");
        ve3.setCliente(clienteService.buscarPorId(1L));
        ve3.setVendedor(vendedorService.buscarPorId(1L));
        ve3.setOportunidad(null);
        ventaService.guardar(ve3);
      }
    };
  }
}
