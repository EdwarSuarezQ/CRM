package com.crm.api;

import com.crm.dto.OportunidadReporte;
import com.crm.entity.Oportunidad;
import com.crm.mapper.ReporteMapper;
import com.crm.service.OportunidadService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/oportunidades")
public class OportunidadApiController {

  private final OportunidadService oportunidadService;
  private final ReporteMapper reporteMapper;

  public OportunidadApiController(OportunidadService oportunidadService, ReporteMapper reporteMapper) {
    this.oportunidadService = oportunidadService;
    this.reporteMapper = reporteMapper;
  }

  @GetMapping
  public List<OportunidadReporte> listar() {
    return oportunidadService.listarTodos().stream().map(reporteMapper::toOportunidadDto).collect(Collectors.toList());
  }

  @GetMapping("/{id}")
  public ResponseEntity<OportunidadReporte> obtener(@PathVariable Long id) {
    Oportunidad o = oportunidadService.buscarPorId(id);
    return o != null ? ResponseEntity.ok(reporteMapper.toOportunidadDto(o)) : ResponseEntity.notFound().build();
  }

  @PostMapping
  public Oportunidad crear(@RequestBody Oportunidad oportunidad) {
    return oportunidadService.guardar(oportunidad);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Oportunidad> actualizar(@PathVariable Long id, @RequestBody Oportunidad oportunidad) {
    if (oportunidadService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    oportunidad.setId(id);
    return ResponseEntity.ok(oportunidadService.guardar(oportunidad));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    if (oportunidadService.buscarPorId(id) == null) {
      return ResponseEntity.notFound().build();
    }
    oportunidadService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
