package com.crm.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.crm.entity.ActividadComercial;
import com.crm.repository.ActividadComercialRepository;

@Service
public class ActividadComercialService {

  @Autowired
  private ActividadComercialRepository actividadComercialRepository;

  public List<ActividadComercial> listarTodos() {
    return actividadComercialRepository.findAll();
  }

  public ActividadComercial guardar(ActividadComercial actividadComercial) {
    return actividadComercialRepository.save(actividadComercial);
  }

  public ActividadComercial buscarPorId(Long id) {
    return actividadComercialRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    actividadComercialRepository.deleteById(id);
  }
}
