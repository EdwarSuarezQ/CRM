package com.crm.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Oportunidad;
import com.crm.repository.OportunidadRepository;

@Service
public class OportunidadService {

  @Autowired
  private OportunidadRepository oportunidadRepository;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private VendedorService vendedorService;

  public List<Oportunidad> listarTodos() {
    return oportunidadRepository.findAll();
  }

  public Oportunidad guardar(Oportunidad oportunidad) {
    if (oportunidad.getFechaCreacion() == null) {
      oportunidad.setFechaCreacion(LocalDate.now());
    }
    if (("Ganado".equals(oportunidad.getEstado()) || "Perdido".equals(oportunidad.getEstado()))
        && oportunidad.getFechaCierre() == null) {
      oportunidad.setFechaCierre(LocalDate.now());
    }
    if ("Nuevo".equals(oportunidad.getEstado())
        || "Contactado".equals(oportunidad.getEstado())
        || "En negociación".equals(oportunidad.getEstado())) {
      oportunidad.setFechaCierre(null);
    }
    return oportunidadRepository.save(oportunidad);
  }

  public Oportunidad guardar(Oportunidad oportunidad, Long clienteId, Long vendedorId) {
    oportunidad.setCliente(clienteId != null ? clienteService.buscarPorId(clienteId) : null);
    oportunidad.setVendedor(vendedorId != null ? vendedorService.buscarPorId(vendedorId) : null);
    return guardar(oportunidad);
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
      oportunidad.setEstado(resultado);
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
