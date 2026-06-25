package com.crm.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.crm.entity.Prospecto;
import com.crm.repository.ProspectoRepository;

@Service
public class ProspectoService {

  @Autowired
  private ProspectoRepository prospectoRepository;

  public List<Prospecto> listarTodos() {
    return prospectoRepository.findAll();
  }

  public Prospecto guardar(Prospecto prospecto) {
    return prospectoRepository.save(prospecto);
  }

  public Prospecto buscarPorId(Long id) {
    return prospectoRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    prospectoRepository.deleteById(id);
  }
}
