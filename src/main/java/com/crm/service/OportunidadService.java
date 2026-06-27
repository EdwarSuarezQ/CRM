package com.crm.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.crm.entity.Oportunidad;
import com.crm.repository.OportunidadRepository;

@Service
public class OportunidadService {

  @Autowired
  private OportunidadRepository oportunidadRepository;

  public List<Oportunidad> listarTodos() {
    return oportunidadRepository.findAll();
  }

  public Oportunidad guardar(Oportunidad oportunidad) {
    // Registrar fechaCreacion automáticamente si no la tiene (nueva o existente sin fecha)
    if (oportunidad.getFechaCreacion() == null) {
      oportunidad.setFechaCreacion(java.time.LocalDate.now());
    }
    // Si el estado es Ganado o Perdido y no tiene fecha de cierre, registrarla automáticamente
    if (("Ganado".equals(oportunidad.getEstado()) || "Perdido".equals(oportunidad.getEstado()))
        && oportunidad.getFechaCierre() == null) {
      oportunidad.setFechaCierre(java.time.LocalDate.now());
    }
    // Si vuelve a un estado abierto, limpiar la fecha de cierre
    if ("Nuevo".equals(oportunidad.getEstado())
        || "Contactado".equals(oportunidad.getEstado())
        || "En negociación".equals(oportunidad.getEstado())) {
      oportunidad.setFechaCierre(null);
    }
    return oportunidadRepository.save(oportunidad);
  }

  public Oportunidad buscarPorId(Long id) {
    return oportunidadRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    oportunidadRepository.deleteById(id);
  }
}
