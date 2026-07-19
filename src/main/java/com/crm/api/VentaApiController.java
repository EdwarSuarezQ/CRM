package com.crm.api;

import com.crm.dto.VentaReporte;
import com.crm.entity.Venta;
import com.crm.mapper.VentaReporteMapper;
import com.crm.service.VentaService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ventas")
public class VentaApiController {

  private final VentaService ventaService;
  private final VentaReporteMapper ventaReporteMapper;

  public VentaApiController(VentaService ventaService, VentaReporteMapper ventaReporteMapper) {
    this.ventaService = ventaService;
    this.ventaReporteMapper = ventaReporteMapper;
  }

  @GetMapping
  public List<VentaReporte> listar() {
    return ventaService.listarTodos().stream().map(ventaReporteMapper::toDto).collect(Collectors.toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<VentaReporte> obtener(@PathVariable Long id) {
    Venta v = ventaService.buscarPorId(id);
    return v != null ? ResponseEntity.ok(ventaReporteMapper.toDto(v)) : ResponseEntity.notFound().build();
  }

  @PostMapping
  public Venta crear(@RequestBody Venta venta) {
    return ventaService.guardar(venta);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Venta> actualizar(@PathVariable Long id, @RequestBody Venta venta) {
    if (ventaService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    venta.setId(id);
    return ResponseEntity.ok(ventaService.guardar(venta));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (ventaService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    ventaService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
