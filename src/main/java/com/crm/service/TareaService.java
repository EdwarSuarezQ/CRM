package com.crm.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Tarea;
import com.crm.repository.TareaRepository;

@Service
public class TareaService {

  @Autowired
  private TareaRepository tareaRepository;

  @Autowired
  private VendedorService vendedorService;

  public List<Tarea> listarTodos() {
    return tareaRepository.findAll();
  }

  public Tarea guardar(Tarea tarea) {
    return tareaRepository.save(tarea);
  }

  public Tarea guardar(Tarea tarea, Long vendedorId) {
    tarea.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    return tareaRepository.save(tarea);
  }

  public Tarea completar(Long id) {
    Tarea tarea = buscarPorId(id);
    if (tarea != null) {
      tarea.setEstado("Completada");
      return tareaRepository.save(tarea);
    }
    return null;
  }

  public Tarea buscarPorId(Long id) {
    return tareaRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    tareaRepository.deleteById(id);
  }

  public List<Tarea> buscar(String estado, Long vendedorId, String prioridad) {
    if (estado != null && !estado.isBlank() && vendedorId != null) {
      return tareaRepository.findByEstadoAndVendedorId(estado, vendedorId);
    }
    if (estado != null && !estado.isBlank()) {
      return tareaRepository.findByEstado(estado);
    }
    if (vendedorId != null) {
      return tareaRepository.findByVendedorId(vendedorId);
    }
    if (prioridad != null && !prioridad.isBlank()) {
      return tareaRepository.findByPrioridad(prioridad);
    }
    return tareaRepository.findAll();
  }

  public long contarPendientes() {
    return tareaRepository.findByEstado("Pendiente").size();
  }

  public long contarVencidas() {
    return tareaRepository.findByFechaVencimientoBefore(LocalDate.now()).size();
  }
}
