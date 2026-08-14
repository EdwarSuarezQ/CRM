package com.crm.api;

import com.crm.dto.ClienteReporte;
import com.crm.entity.Cliente;
import com.crm.mapper.ReporteMapper;
import com.crm.service.ClienteService;
import com.crm.service.ReporteService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clientes")
public class ClienteApiController {

  private final ClienteService clienteService;
  private final ReporteMapper reporteMapper;
  private final ReporteService reporteService;

  public ClienteApiController(ClienteService clienteService, ReporteMapper reporteMapper,
      ReporteService reporteService) {
    this.clienteService = clienteService;
    this.reporteMapper = reporteMapper;
    this.reporteService = reporteService;
  }

  @GetMapping
  public List<ClienteReporte> listar() {
    return reporteService.datosClientes();
  }

  @GetMapping("/{id}")
  public ResponseEntity<ClienteReporte> obtener(@PathVariable Long id) {
    Cliente c = clienteService.buscarPorId(id);
    return c != null ? ResponseEntity.ok(reporteMapper.toClienteDto(c)) : ResponseEntity.notFound().build();
  }

  @PostMapping
  public Cliente crear(@RequestBody Cliente cliente) {
    return clienteService.guardar(cliente);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Cliente> actualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
    if (clienteService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    cliente.setId(id);
    return ResponseEntity.ok(clienteService.guardar(cliente));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (clienteService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    clienteService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
