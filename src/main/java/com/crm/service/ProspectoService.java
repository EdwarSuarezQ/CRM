package com.crm.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.EstadoProspecto;
import com.crm.entity.Prospecto;
import com.crm.repository.EstadoProspectoRepository;
import com.crm.repository.ProspectoRepository;

@Service
public class ProspectoService {

  @Autowired
  private ProspectoRepository prospectoRepository;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoProspectoRepository estadoProspectoRepository;

  public List<Prospecto> listarTodos() {
    return prospectoRepository.findAll();
  }

  public Prospecto guardar(Prospecto prospecto) {
    resolverEstado(prospecto);
    return prospectoRepository.save(prospecto);
  }

  public Prospecto guardar(Prospecto prospecto, Long vendedorId) {
    prospecto.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    resolverEstado(prospecto);
    return prospectoRepository.save(prospecto);
  }

  private void resolverEstado(Prospecto prospecto) {
    if (prospecto.getEstadoNombre() != null && !prospecto.getEstadoNombre().isBlank()) {
      prospecto.setEstado(estadoProspectoRepository.findByNombre(prospecto.getEstadoNombre()).orElse(null));
    }
  }

  public Prospecto buscarPorId(Long id) {
    return prospectoRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    prospectoRepository.deleteById(id);
  }

  public List<Prospecto> buscar(String nombre, String estado, Long vendedorId,
                                LocalDate fechaInicio, LocalDate fechaFin) {
    return prospectoRepository.buscar(
        (nombre != null && !nombre.isBlank()) ? nombre : null,
        (estado != null && !estado.isBlank()) ? estado : null,
        vendedorId, fechaInicio, fechaFin);
  }
}
