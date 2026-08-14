package com.crm.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.EstadoOportunidad;
import com.crm.entity.Oportunidad;
import com.crm.repository.EstadoOportunidadRepository;
import com.crm.repository.OportunidadRepository;

@Service
public class OportunidadService {

  @Autowired
  private OportunidadRepository oportunidadRepository;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  @Autowired
  private EstadoOportunidadRepository estadoOportunidadRepository;

  public List<Oportunidad> listarTodos() {
    return oportunidadRepository.findAll();
  }

  public Oportunidad guardar(Oportunidad oportunidad) {
    if (oportunidad.getFechaCreacion() == null) {
      oportunidad.setFechaCreacion(LocalDate.now());
    }
    resolverEstado(oportunidad);
    if (oportunidad.getEstado() != null
        && ("Ganado".equals(oportunidad.getEstado().getNombre())
            || "Perdido".equals(oportunidad.getEstado().getNombre()))
        && oportunidad.getFechaCierre() == null) {
      oportunidad.setFechaCierre(LocalDate.now());
    }
    return oportunidadRepository.save(oportunidad);
  }

  public Oportunidad guardar(Oportunidad oportunidad, Long clienteId, Long vendedorId) {
    oportunidad.setCliente(clienteId != null ? clienteService.buscarPorId(clienteId) : null);
    oportunidad.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    return guardar(oportunidad);
  }

  private void resolverEstado(Oportunidad oportunidad) {
    if (oportunidad.getEstadoNombre() != null && !oportunidad.getEstadoNombre().isBlank()) {
      oportunidad.setEstado(estadoOportunidadRepository.findByNombre(oportunidad.getEstadoNombre()).orElse(null));
    }
  }

  public Oportunidad buscarPorId(Long id) {
    return oportunidadRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    oportunidadRepository.deleteById(id);
  }

  public Oportunidad cerrar(Long id, String resultado) {
    Oportunidad oportunidad = buscarPorId(id);
    if (oportunidad != null) {
      oportunidad.setEstado(estadoOportunidadRepository.findByNombre(resultado).orElse(null));
      return guardar(oportunidad);
    }
    return null;
  }

  public List<Oportunidad> buscar(String nombre, String estado, Long vendedorId,
                                  LocalDate fechaInicio, LocalDate fechaFin) {
    return oportunidadRepository.buscar(
        (nombre != null && !nombre.isBlank()) ? nombre : null,
        (estado != null && !estado.isBlank()) ? estado : null,
        vendedorId, fechaInicio, fechaFin);
  }
}
