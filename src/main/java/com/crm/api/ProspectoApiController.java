package com.crm.api;

import com.crm.dto.ProspectoReporte;
import com.crm.entity.Prospecto;
import com.crm.mapper.ReporteMapper;
import com.crm.service.ProspectoService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prospectos")
public class ProspectoApiController {

  private final ProspectoService prospectoService;
  private final ReporteMapper reporteMapper;

  public ProspectoApiController(ProspectoService prospectoService, ReporteMapper reporteMapper) {
    this.prospectoService = prospectoService;
    this.reporteMapper = reporteMapper;
  }

  @GetMapping
  public List<ProspectoReporte> listar() {
    return prospectoService.listarTodos().stream().map(reporteMapper::toProspectoDto).collect(Collectors.toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProspectoReporte> obtener(@PathVariable Long id) {
    Prospecto p = prospectoService.buscarPorId(id);
    return p != null ? ResponseEntity.ok(reporteMapper.toProspectoDto(p)) : ResponseEntity.notFound().build();
  }

  @PostMapping
  public Prospecto crear(@RequestBody Prospecto prospecto) {
    return prospectoService.guardar(prospecto);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Prospecto> actualizar(@PathVariable Long id, @RequestBody Prospecto prospecto) {
    if (prospectoService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    prospecto.setId(id);
    return ResponseEntity.ok(prospectoService.guardar(prospecto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (prospectoService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    prospectoService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
