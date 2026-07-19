package com.crm.api;

import com.crm.dto.TareaReporte;
import com.crm.entity.Tarea;
import com.crm.mapper.ReporteMapper;
import com.crm.service.TareaService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tareas")
public class TareaApiController {

  private final TareaService tareaService;
  private final ReporteMapper reporteMapper;

  public TareaApiController(TareaService tareaService, ReporteMapper reporteMapper) {
    this.tareaService = tareaService;
    this.reporteMapper = reporteMapper;
  }

  @GetMapping
  public List<TareaReporte> listar() {
    return tareaService.listarTodos().stream().map(reporteMapper::toTareaDto).collect(Collectors.toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<TareaReporte> obtener(@PathVariable Long id) {
    Tarea t = tareaService.buscarPorId(id);
    return t != null ? ResponseEntity.ok(reporteMapper.toTareaDto(t)) : ResponseEntity.notFound().build();
  }

  @PostMapping
  public Tarea crear(@RequestBody Tarea tarea) {
    return tareaService.guardar(tarea);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Tarea> actualizar(@PathVariable Long id, @RequestBody Tarea tarea) {
    if (tareaService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    tarea.setId(id);
    return ResponseEntity.ok(tareaService.guardar(tarea));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (tareaService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    tareaService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
