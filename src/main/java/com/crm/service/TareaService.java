package com.crm.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.EstadoTarea;
import com.crm.entity.PrioridadTarea;
import com.crm.entity.Tarea;
import com.crm.repository.EstadoTareaRepository;
import com.crm.repository.PrioridadTareaRepository;
import com.crm.repository.TareaRepository;

@Service
public class TareaService {

  @Autowired
  private TareaRepository tareaRepository;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private EstadoTareaRepository estadoTareaRepository;

  @Autowired
  private PrioridadTareaRepository prioridadTareaRepository;

  public List<Tarea> listarTodos() {
    return tareaRepository.findAll();
  }

  public Tarea guardar(Tarea tarea) {
    resolverEstado(tarea);
    return tareaRepository.save(tarea);
  }

  public Tarea guardar(Tarea tarea, Long vendedorId, Long clienteId, Long oportunidadId) {
    tarea.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    tarea.setCliente(clienteId != null ? clienteService.buscarPorId(clienteId) : null);
    tarea.setOportunidad(oportunidadId != null ? oportunidadService.buscarPorId(oportunidadId) : null);
    return guardar(tarea);
  }

  private void resolverEstado(Tarea tarea) {
    if (tarea.getEstadoNombre() != null && !tarea.getEstadoNombre().isBlank()) {
      tarea.setEstado(estadoTareaRepository.findByNombre(tarea.getEstadoNombre()).orElse(null));
    }
    if (tarea.getPrioridadNombre() != null && !tarea.getPrioridadNombre().isBlank()) {
      tarea.setPrioridad(prioridadTareaRepository.findByNombre(tarea.getPrioridadNombre()).orElse(null));
    }
  }

  public Tarea completar(Long id) {
    Tarea tarea = buscarPorId(id);
    if (tarea != null) {
      tarea.setEstado(estadoTareaRepository.findByNombre("Completada").orElse(tarea.getEstado()));
      return tareaRepository.save(tarea);
    }
    return null;
  }

  public Tarea reabrir(Long id) {
    Tarea tarea = buscarPorId(id);
    if (tarea != null) {
      tarea.setEstado(estadoTareaRepository.findByNombre("Pendiente").orElse(tarea.getEstado()));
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

  public Page<Tarea> buscar(String estado, Long vendedorId, String prioridad, Pageable pageable) {
    List<Tarea> filtradas = buscar(estado, vendedorId, prioridad);
    int total = filtradas.size();
    int start = (int) pageable.getOffset();
    if (start >= total) {
      return new PageImpl<>(List.of(), pageable, total);
    }
    int end = Math.min(start + pageable.getPageSize(), total);
    return new PageImpl<>(filtradas.subList(start, end), pageable, total);
  }

  public long contarPendientes() {
    return tareaRepository.findByEstado("Pendiente").size();
  }

  public long contarVencidas() {
    return tareaRepository.findByFechaVencimientoBefore(LocalDate.now()).size();
  }
}
