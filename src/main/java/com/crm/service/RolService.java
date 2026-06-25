package com.crm.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.crm.entity.Rol;
import com.crm.repository.RolRepository;

@Service
public class RolService {

  @Autowired
  private RolRepository rolRepository;

  public List<Rol> listarTodos() {
    return rolRepository.findAll();
  }

  public Rol guardar(Rol rol) {
    return rolRepository.save(rol);
  }

  public Rol buscarPorId(Long id) {
    return rolRepository.findById(id).orElse(null);
  }

  public void eliminar(Long id) {
    rolRepository.deleteById(id);
  }
}
