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
    return oportunidadRepository.save(oportunidad);
  }

  public Oportunidad buscarPorId(Long id) {
    return oportunidadRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    oportunidadRepository.deleteById(id);
  }
}
